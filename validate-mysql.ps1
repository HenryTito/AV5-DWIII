function Invoke-Api {
    param(
        [string]$Method,
        [string]$Url,
        $Body,
        [string]$Token
    )

    $headers = @{}
    if ($Token) {
        $headers['Authorization'] = "Bearer $Token"
    }

    $jsonBody = $null
    if ($null -ne $Body) {
        $jsonBody = $Body | ConvertTo-Json -Depth 10 -Compress
    }

    try {
        if ($null -ne $jsonBody) {
            $response = Invoke-WebRequest -UseBasicParsing -Method $Method -Uri $Url -Headers $headers -ContentType 'application/json' -Body $jsonBody
        }
        else {
            $response = Invoke-WebRequest -UseBasicParsing -Method $Method -Uri $Url -Headers $headers
        }

        return [pscustomobject]@{
            Status = [int]$response.StatusCode
            Body = [string]$response.Content
            RequestJson = $jsonBody
        }
    }
    catch {
        $resp = $_.Exception.Response
        if ($null -eq $resp) {
            throw
        }

        $stream = $resp.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $content = $reader.ReadToEnd()
        $reader.Close()

        return [pscustomobject]@{
            Status = [int]$resp.StatusCode
            Body = [string]$content
            RequestJson = $jsonBody
        }
    }
}

function Add-Result {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        $BodyObj,
        $Response,
        [bool]$Passed,
        [string]$Summary
    )

    $script:results += [pscustomobject]@{
        name = $Name
        method = $Method
        url = $Url
        body = if ($null -ne $BodyObj) { $BodyObj | ConvertTo-Json -Depth 10 -Compress } else { $null }
        status = $Response.Status
        responseSummary = $Summary
        passed = $Passed
    }
}

function Get-CollectionSummary {
    param(
        $Items
    )

    $normalized = @($Items)
    $count = $normalized.Count
    $firstId = if ($count -gt 0) { $normalized[0].id } else { $null }

    return [pscustomobject]@{
        Count = $count
        FirstId = $firstId
    }
}

$results = @()

$currentYear = (Get-Date).Year
$vendasInicio = '{0}-01-01' -f $currentYear
$vendasFim = '{0}-12-31' -f $currentYear

$loginBody = [ordered]@{
    nomeUsuario = 'admin'
    senha = '123456'
    codigoBarra = $null
}

$unauth = Invoke-Api -Method 'GET' -Url 'http://localhost:8082/empresas' -Body $null -Token $null
$unauthSummary = "Expected 401 without token; body=" + (($unauth.Body -replace '\s+', ' ').Trim())
Add-Result -Name 'Unauthorized protected endpoint' -Method 'GET' -Url 'http://localhost:8082/empresas' -BodyObj $null -Response $unauth -Passed ($unauth.Status -eq 401) -Summary $unauthSummary.Substring(0, [Math]::Min(160, $unauthSummary.Length))

$login = Invoke-Api -Method 'POST' -Url 'http://localhost:8081/auth/login' -Body $loginBody -Token $null
$loginJson = $login.Body | ConvertFrom-Json
$token = $loginJson.accessToken
Add-Result -Name 'Auth login' -Method 'POST' -Url 'http://localhost:8081/auth/login' -BodyObj $loginBody -Response $login -Passed (($login.Status -eq 200) -and -not [string]::IsNullOrWhiteSpace($token)) -Summary "tokenType=$($loginJson.tokenType); expiresAt=$($loginJson.expiresAt)"

$tokenBody = [ordered]@{ token = $token }
$validate = Invoke-Api -Method 'POST' -Url 'http://localhost:8081/auth/validate' -Body $tokenBody -Token $null
$validateJson = $validate.Body | ConvertFrom-Json
Add-Result -Name 'Auth validate' -Method 'POST' -Url 'http://localhost:8081/auth/validate' -BodyObj $tokenBody -Response $validate -Passed (($validate.Status -eq 200) -and $validateJson.valid -and ($validateJson.userId -eq 1)) -Summary "valid=$($validateJson.valid); userId=$($validateJson.userId); empresaId=$($validateJson.empresaId); roles=$($validateJson.roles -join ',')"

$refresh = Invoke-Api -Method 'POST' -Url 'http://localhost:8081/auth/refresh' -Body $tokenBody -Token $null
$refreshJson = $refresh.Body | ConvertFrom-Json
$token = $refreshJson.accessToken
Add-Result -Name 'Auth refresh' -Method 'POST' -Url 'http://localhost:8081/auth/refresh' -BodyObj $tokenBody -Response $refresh -Passed (($refresh.Status -eq 200) -and -not [string]::IsNullOrWhiteSpace($token)) -Summary "tokenType=$($refreshJson.tokenType); expiresAt=$($refreshJson.expiresAt)"

$clientes = Invoke-Api -Method 'GET' -Url 'http://localhost:8083/empresas/1/clientes' -Body $null -Token $token
$clientesJson = $clientes.Body | ConvertFrom-Json
$clientesSummary = Get-CollectionSummary $clientesJson
Add-Result -Name 'Clientes por empresa' -Method 'GET' -Url 'http://localhost:8083/empresas/1/clientes' -BodyObj $null -Response $clientes -Passed (($clientes.Status -eq 200) -and ($clientesSummary.Count -ge 1)) -Summary "count=$($clientesSummary.Count); firstId=$($clientesSummary.FirstId)"

$funcionarios = Invoke-Api -Method 'GET' -Url 'http://localhost:8083/empresas/1/funcionarios' -Body $null -Token $token
$funcionariosJson = $funcionarios.Body | ConvertFrom-Json
$funcionariosSummary = Get-CollectionSummary $funcionariosJson
Add-Result -Name 'Funcionarios por empresa' -Method 'GET' -Url 'http://localhost:8083/empresas/1/funcionarios' -BodyObj $null -Response $funcionarios -Passed (($funcionarios.Status -eq 200) -and ($funcionariosSummary.Count -ge 3)) -Summary "count=$($funcionariosSummary.Count); firstId=$($funcionariosSummary.FirstId)"

$mercadoriasEmpresa = Invoke-Api -Method 'GET' -Url 'http://localhost:8084/empresas/1/mercadorias' -Body $null -Token $token
$mercadoriasEmpresaJson = $mercadoriasEmpresa.Body | ConvertFrom-Json
$mercadoriasSummary = Get-CollectionSummary $mercadoriasEmpresaJson
Add-Result -Name 'Mercadorias por empresa' -Method 'GET' -Url 'http://localhost:8084/empresas/1/mercadorias' -BodyObj $null -Response $mercadoriasEmpresa -Passed (($mercadoriasEmpresa.Status -eq 200) -and ($mercadoriasSummary.Count -ge 1)) -Summary "count=$($mercadoriasSummary.Count); firstId=$($mercadoriasSummary.FirstId)"

$servicosEmpresa = Invoke-Api -Method 'GET' -Url 'http://localhost:8084/empresas/1/servicos' -Body $null -Token $token
$servicosEmpresaJson = $servicosEmpresa.Body | ConvertFrom-Json
$servicosSummary = Get-CollectionSummary $servicosEmpresaJson
Add-Result -Name 'Servicos por empresa' -Method 'GET' -Url 'http://localhost:8084/empresas/1/servicos' -BodyObj $null -Response $servicosEmpresa -Passed (($servicosEmpresa.Status -eq 200) -and ($servicosSummary.Count -ge 1)) -Summary "count=$($servicosSummary.Count); firstId=$($servicosSummary.FirstId)"

$vendasEmpresaUrl = "http://localhost:8085/empresas/1/vendas?inicio=$vendasInicio&fim=$vendasFim"
$vendasEmpresa = Invoke-Api -Method 'GET' -Url $vendasEmpresaUrl -Body $null -Token $token
$vendasEmpresaJson = $vendasEmpresa.Body | ConvertFrom-Json
$vendasSummary = Get-CollectionSummary $vendasEmpresaJson
Add-Result -Name 'Vendas por empresa e periodo' -Method 'GET' -Url $vendasEmpresaUrl -BodyObj $null -Response $vendasEmpresa -Passed (($vendasEmpresa.Status -eq 200) -and ($vendasSummary.Count -ge 1)) -Summary "ano=$currentYear; count=$($vendasSummary.Count); firstId=$($vendasSummary.FirstId)"

$veiculosEmpresa = Invoke-Api -Method 'GET' -Url 'http://localhost:8086/empresas/1/veiculos' -Body $null -Token $token
$veiculosEmpresaJson = $veiculosEmpresa.Body | ConvertFrom-Json
$veiculosSummary = Get-CollectionSummary $veiculosEmpresaJson
Add-Result -Name 'Veiculos por empresa' -Method 'GET' -Url 'http://localhost:8086/empresas/1/veiculos' -BodyObj $null -Response $veiculosEmpresa -Passed (($veiculosEmpresa.Status -eq 200) -and ($veiculosSummary.Count -ge 1)) -Summary "count=$($veiculosSummary.Count); firstId=$($veiculosSummary.FirstId)"

$empresaCreateBody = [ordered]@{
    razaoSocial = 'Oficina Validacao MySQL LTDA'
    nomeFantasia = 'Validacao MySQL'
    endereco = [ordered]@{
        estado = 'SP'
        cidade = 'Sao Paulo'
        bairro = 'Mooca'
        rua = 'Rua A'
        numero = '10'
        codigoPostal = '03100000'
        informacoesAdicionais = 'CRUD mysql'
    }
    telefones = @([ordered]@{ ddd = '11'; numero = '33334444' })
}
$empresaCreate = Invoke-Api -Method 'POST' -Url 'http://localhost:8082/empresas' -Body $empresaCreateBody -Token $token
$empresaCreateJson = $empresaCreate.Body | ConvertFrom-Json
$empresaId = $empresaCreateJson.id
Add-Result -Name 'Empresas CREATE' -Method 'POST' -Url 'http://localhost:8082/empresas' -BodyObj $empresaCreateBody -Response $empresaCreate -Passed ($empresaCreate.Status -eq 201 -and $empresaId) -Summary "createdId=$empresaId; nomeFantasia=$($empresaCreateJson.nomeFantasia)"

$empresaList = Invoke-Api -Method 'GET' -Url 'http://localhost:8082/empresas' -Body $null -Token $token
$empresaListJson = $empresaList.Body | ConvertFrom-Json
$empresaFound = (($empresaListJson | Where-Object { $_.id -eq $empresaId } | Measure-Object).Count -eq 1)
Add-Result -Name 'Empresas LIST' -Method 'GET' -Url 'http://localhost:8082/empresas' -BodyObj $null -Response $empresaList -Passed (($empresaList.Status -eq 200) -and $empresaFound) -Summary "count=$(($empresaListJson | Measure-Object).Count); containsCreated=$empresaFound"

$empresaGet = Invoke-Api -Method 'GET' -Url ("http://localhost:8082/empresas/$empresaId") -Body $null -Token $token
$empresaGetJson = $empresaGet.Body | ConvertFrom-Json
Add-Result -Name 'Empresas GET by id' -Method 'GET' -Url ("http://localhost:8082/empresas/$empresaId") -BodyObj $null -Response $empresaGet -Passed (($empresaGet.Status -eq 200) -and ($empresaGetJson.id -eq $empresaId)) -Summary "id=$($empresaGetJson.id); razaoSocial=$($empresaGetJson.razaoSocial)"

$empresaUpdateBody = [ordered]@{
    razaoSocial = 'Oficina Validacao MySQL Atualizada LTDA'
    nomeFantasia = 'Validacao MySQL Atualizada'
    endereco = [ordered]@{
        estado = 'SP'
        cidade = 'Sao Paulo'
        bairro = 'Mooca'
        rua = 'Rua B'
        numero = '20'
        codigoPostal = '03100001'
        informacoesAdicionais = 'CRUD mysql update'
    }
    telefones = @([ordered]@{ ddd = '11'; numero = '99998888' })
}
$empresaUpdate = Invoke-Api -Method 'PUT' -Url ("http://localhost:8082/empresas/$empresaId") -Body $empresaUpdateBody -Token $token
$empresaUpdateJson = $empresaUpdate.Body | ConvertFrom-Json
Add-Result -Name 'Empresas UPDATE' -Method 'PUT' -Url ("http://localhost:8082/empresas/$empresaId") -BodyObj $empresaUpdateBody -Response $empresaUpdate -Passed (($empresaUpdate.Status -eq 200) -and ($empresaUpdateJson.nomeFantasia -eq 'Validacao MySQL Atualizada')) -Summary "updatedNomeFantasia=$($empresaUpdateJson.nomeFantasia)"

$empresaDelete = Invoke-Api -Method 'DELETE' -Url ("http://localhost:8082/empresas/$empresaId") -Body $null -Token $token
Add-Result -Name 'Empresas DELETE' -Method 'DELETE' -Url ("http://localhost:8082/empresas/$empresaId") -BodyObj $null -Response $empresaDelete -Passed ($empresaDelete.Status -eq 204) -Summary 'deleted with 204'

$usuarioSuffix = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$usuarioCreateBody = [ordered]@{
    nome = 'Usuario Validacao'
    nomeSocial = 'Usuario Validacao MySQL'
    empresaId = 1
    perfis = @('ROLE_CLIENTE')
    endereco = [ordered]@{
        estado = 'SP'
        cidade = 'Sao Paulo'
        bairro = 'Centro'
        rua = 'Rua Usuario'
        numero = '123'
        codigoPostal = '01001000'
        informacoesAdicionais = 'CRUD usuario'
    }
    telefones = @([ordered]@{ ddd = '11'; numero = '988887777' })
    documentos = @([ordered]@{ tipo = 'CPF'; dataEmissao = '2024-01-01'; numero = "55555$usuarioSuffix" })
    emails = @([ordered]@{ endereco = "usuario$usuarioSuffix@automanager.local" })
    credenciaisUsuarioSenha = @([ordered]@{ nomeUsuario = "usuario$usuarioSuffix"; senha = '123456'; inativo = $false })
    credenciaisCodigoBarra = @([ordered]@{ codigo = [long](200000 + $usuarioSuffix); inativo = $false })
}
$usuarioCreate = Invoke-Api -Method 'POST' -Url 'http://localhost:8083/usuarios' -Body $usuarioCreateBody -Token $token
$usuarioCreateJson = $usuarioCreate.Body | ConvertFrom-Json
$usuarioId = $usuarioCreateJson.id
Add-Result -Name 'Usuarios CREATE' -Method 'POST' -Url 'http://localhost:8083/usuarios' -BodyObj $usuarioCreateBody -Response $usuarioCreate -Passed ($usuarioCreate.Status -eq 201 -and $usuarioId) -Summary "createdId=$usuarioId; nome=$($usuarioCreateJson.nome)"

$usuarioList = Invoke-Api -Method 'GET' -Url 'http://localhost:8083/usuarios?empresaId=1' -Body $null -Token $token
$usuarioListJson = $usuarioList.Body | ConvertFrom-Json
$usuarioFound = (($usuarioListJson | Where-Object { $_.id -eq $usuarioId } | Measure-Object).Count -eq 1)
Add-Result -Name 'Usuarios LIST' -Method 'GET' -Url 'http://localhost:8083/usuarios?empresaId=1' -BodyObj $null -Response $usuarioList -Passed (($usuarioList.Status -eq 200) -and $usuarioFound) -Summary "count=$(($usuarioListJson | Measure-Object).Count); containsCreated=$usuarioFound"

$usuarioGet = Invoke-Api -Method 'GET' -Url ("http://localhost:8083/usuarios/$usuarioId") -Body $null -Token $token
$usuarioGetJson = $usuarioGet.Body | ConvertFrom-Json
Add-Result -Name 'Usuarios GET by id' -Method 'GET' -Url ("http://localhost:8083/usuarios/$usuarioId") -BodyObj $null -Response $usuarioGet -Passed (($usuarioGet.Status -eq 200) -and ($usuarioGetJson.id -eq $usuarioId)) -Summary "id=$($usuarioGetJson.id); perfis=$($usuarioGetJson.perfis -join ',')"

$usuarioUpdateBody = [ordered]@{
    nome = 'Usuario Validacao Atualizado'
    nomeSocial = 'Usuario Validacao Atualizado MySQL'
    empresaId = 1
    perfis = @('ROLE_CLIENTE')
    endereco = [ordered]@{
        estado = 'SP'
        cidade = 'Sao Paulo'
        bairro = 'Centro'
        rua = 'Rua Usuario Nova'
        numero = '124'
        codigoPostal = '01001001'
        informacoesAdicionais = 'CRUD usuario update'
    }
    telefones = @([ordered]@{ ddd = '11'; numero = '977776666' })
    documentos = @([ordered]@{ tipo = 'CPF'; dataEmissao = '2024-01-02'; numero = "66666$usuarioSuffix" })
    emails = @([ordered]@{ endereco = "usuario.atualizado$usuarioSuffix@automanager.local" })
    credenciaisUsuarioSenha = @([ordered]@{ nomeUsuario = "usuario.atualizado$usuarioSuffix"; senha = '654321'; inativo = $false })
    credenciaisCodigoBarra = @([ordered]@{ codigo = [long](300000 + $usuarioSuffix); inativo = $false })
}
$usuarioUpdate = Invoke-Api -Method 'PUT' -Url ("http://localhost:8083/usuarios/$usuarioId") -Body $usuarioUpdateBody -Token $token
$usuarioUpdateJson = $usuarioUpdate.Body | ConvertFrom-Json
Add-Result -Name 'Usuarios UPDATE' -Method 'PUT' -Url ("http://localhost:8083/usuarios/$usuarioId") -BodyObj $usuarioUpdateBody -Response $usuarioUpdate -Passed (($usuarioUpdate.Status -eq 200) -and ($usuarioUpdateJson.nome -eq 'Usuario Validacao Atualizado')) -Summary "updatedNome=$($usuarioUpdateJson.nome)"

$usuarioDelete = Invoke-Api -Method 'DELETE' -Url ("http://localhost:8083/usuarios/$usuarioId") -Body $null -Token $token
Add-Result -Name 'Usuarios DELETE' -Method 'DELETE' -Url ("http://localhost:8083/usuarios/$usuarioId") -BodyObj $null -Response $usuarioDelete -Passed ($usuarioDelete.Status -eq 204) -Summary 'deleted with 204'

$mercadoriaCreateBody = [ordered]@{
    empresaId = 1
    validade = '2026-12-31'
    fabricacao = '2026-01-01'
    nome = 'Filtro Validacao'
    valor = 49.9
    quantidade = 7
    descricao = 'Peça criada no teste MySQL'
}
$mercadoriaCreate = Invoke-Api -Method 'POST' -Url 'http://localhost:8084/mercadorias' -Body $mercadoriaCreateBody -Token $token
$mercadoriaCreateJson = $mercadoriaCreate.Body | ConvertFrom-Json
$mercadoriaId = $mercadoriaCreateJson.id
Add-Result -Name 'Mercadorias CREATE' -Method 'POST' -Url 'http://localhost:8084/mercadorias' -BodyObj $mercadoriaCreateBody -Response $mercadoriaCreate -Passed ($mercadoriaCreate.Status -eq 201 -and $mercadoriaId) -Summary "createdId=$mercadoriaId; nome=$($mercadoriaCreateJson.nome)"

$mercadoriaList = Invoke-Api -Method 'GET' -Url 'http://localhost:8084/mercadorias?empresaId=1' -Body $null -Token $token
$mercadoriaListJson = $mercadoriaList.Body | ConvertFrom-Json
$mercadoriaFound = (($mercadoriaListJson | Where-Object { $_.id -eq $mercadoriaId } | Measure-Object).Count -eq 1)
Add-Result -Name 'Mercadorias LIST' -Method 'GET' -Url 'http://localhost:8084/mercadorias?empresaId=1' -BodyObj $null -Response $mercadoriaList -Passed (($mercadoriaList.Status -eq 200) -and $mercadoriaFound) -Summary "count=$(($mercadoriaListJson | Measure-Object).Count); containsCreated=$mercadoriaFound"

$mercadoriaGet = Invoke-Api -Method 'GET' -Url ("http://localhost:8084/mercadorias/$mercadoriaId") -Body $null -Token $token
$mercadoriaGetJson = $mercadoriaGet.Body | ConvertFrom-Json
Add-Result -Name 'Mercadorias GET by id' -Method 'GET' -Url ("http://localhost:8084/mercadorias/$mercadoriaId") -BodyObj $null -Response $mercadoriaGet -Passed (($mercadoriaGet.Status -eq 200) -and ($mercadoriaGetJson.id -eq $mercadoriaId)) -Summary "id=$($mercadoriaGetJson.id); nome=$($mercadoriaGetJson.nome)"

$mercadoriaUpdateBody = [ordered]@{
    empresaId = 1
    validade = '2027-01-31'
    fabricacao = '2026-02-01'
    nome = 'Filtro Validacao Atualizado'
    valor = 59.9
    quantidade = 9
    descricao = 'Peça atualizada no teste MySQL'
}
$mercadoriaUpdate = Invoke-Api -Method 'PUT' -Url ("http://localhost:8084/mercadorias/$mercadoriaId") -Body $mercadoriaUpdateBody -Token $token
$mercadoriaUpdateJson = $mercadoriaUpdate.Body | ConvertFrom-Json
Add-Result -Name 'Mercadorias UPDATE' -Method 'PUT' -Url ("http://localhost:8084/mercadorias/$mercadoriaId") -BodyObj $mercadoriaUpdateBody -Response $mercadoriaUpdate -Passed (($mercadoriaUpdate.Status -eq 200) -and ($mercadoriaUpdateJson.nome -eq 'Filtro Validacao Atualizado')) -Summary "updatedNome=$($mercadoriaUpdateJson.nome)"

$mercadoriaDelete = Invoke-Api -Method 'DELETE' -Url ("http://localhost:8084/mercadorias/$mercadoriaId") -Body $null -Token $token
Add-Result -Name 'Mercadorias DELETE' -Method 'DELETE' -Url ("http://localhost:8084/mercadorias/$mercadoriaId") -BodyObj $null -Response $mercadoriaDelete -Passed ($mercadoriaDelete.Status -eq 204) -Summary 'deleted with 204'

$servicoCreateBody = [ordered]@{
    empresaId = 1
    nome = 'Servico Validacao'
    valor = 199.9
    descricao = 'Serviço criado no teste MySQL'
}
$servicoCreate = Invoke-Api -Method 'POST' -Url 'http://localhost:8084/servicos' -Body $servicoCreateBody -Token $token
$servicoCreateJson = $servicoCreate.Body | ConvertFrom-Json
$servicoId = $servicoCreateJson.id
Add-Result -Name 'Servicos CREATE' -Method 'POST' -Url 'http://localhost:8084/servicos' -BodyObj $servicoCreateBody -Response $servicoCreate -Passed ($servicoCreate.Status -eq 201 -and $servicoId) -Summary "createdId=$servicoId; nome=$($servicoCreateJson.nome)"

$servicoList = Invoke-Api -Method 'GET' -Url 'http://localhost:8084/servicos?empresaId=1' -Body $null -Token $token
$servicoListJson = $servicoList.Body | ConvertFrom-Json
$servicoFound = (($servicoListJson | Where-Object { $_.id -eq $servicoId } | Measure-Object).Count -eq 1)
Add-Result -Name 'Servicos LIST' -Method 'GET' -Url 'http://localhost:8084/servicos?empresaId=1' -BodyObj $null -Response $servicoList -Passed (($servicoList.Status -eq 200) -and $servicoFound) -Summary "count=$(($servicoListJson | Measure-Object).Count); containsCreated=$servicoFound"

$servicoGet = Invoke-Api -Method 'GET' -Url ("http://localhost:8084/servicos/$servicoId") -Body $null -Token $token
$servicoGetJson = $servicoGet.Body | ConvertFrom-Json
Add-Result -Name 'Servicos GET by id' -Method 'GET' -Url ("http://localhost:8084/servicos/$servicoId") -BodyObj $null -Response $servicoGet -Passed (($servicoGet.Status -eq 200) -and ($servicoGetJson.id -eq $servicoId)) -Summary "id=$($servicoGetJson.id); nome=$($servicoGetJson.nome)"

$servicoUpdateBody = [ordered]@{
    empresaId = 1
    nome = 'Servico Validacao Atualizado'
    valor = 249.9
    descricao = 'Serviço atualizado no teste MySQL'
}
$servicoUpdate = Invoke-Api -Method 'PUT' -Url ("http://localhost:8084/servicos/$servicoId") -Body $servicoUpdateBody -Token $token
$servicoUpdateJson = $servicoUpdate.Body | ConvertFrom-Json
Add-Result -Name 'Servicos UPDATE' -Method 'PUT' -Url ("http://localhost:8084/servicos/$servicoId") -BodyObj $servicoUpdateBody -Response $servicoUpdate -Passed (($servicoUpdate.Status -eq 200) -and ($servicoUpdateJson.nome -eq 'Servico Validacao Atualizado')) -Summary "updatedNome=$($servicoUpdateJson.nome)"

$servicoDelete = Invoke-Api -Method 'DELETE' -Url ("http://localhost:8084/servicos/$servicoId") -Body $null -Token $token
Add-Result -Name 'Servicos DELETE' -Method 'DELETE' -Url ("http://localhost:8084/servicos/$servicoId") -BodyObj $null -Response $servicoDelete -Passed ($servicoDelete.Status -eq 204) -Summary 'deleted with 204'

$veiculoCreateBody = [ordered]@{
    tipo = 'SEDA'
    modelo = 'Cronos Validacao'
    placa = 'VAL1D26'
    proprietarioId = 4
    empresaId = 1
}
$veiculoCreate = Invoke-Api -Method 'POST' -Url 'http://localhost:8086/veiculos' -Body $veiculoCreateBody -Token $token
$veiculoCreateJson = $veiculoCreate.Body | ConvertFrom-Json
$veiculoId = $veiculoCreateJson.id
Add-Result -Name 'Veiculos CREATE' -Method 'POST' -Url 'http://localhost:8086/veiculos' -BodyObj $veiculoCreateBody -Response $veiculoCreate -Passed ($veiculoCreate.Status -eq 201 -and $veiculoId) -Summary "createdId=$veiculoId; placa=$($veiculoCreateJson.placa)"

$veiculoList = Invoke-Api -Method 'GET' -Url 'http://localhost:8086/veiculos?empresaId=1' -Body $null -Token $token
$veiculoListJson = $veiculoList.Body | ConvertFrom-Json
$veiculoFound = (($veiculoListJson | Where-Object { $_.id -eq $veiculoId } | Measure-Object).Count -eq 1)
Add-Result -Name 'Veiculos LIST' -Method 'GET' -Url 'http://localhost:8086/veiculos?empresaId=1' -BodyObj $null -Response $veiculoList -Passed (($veiculoList.Status -eq 200) -and $veiculoFound) -Summary "count=$(($veiculoListJson | Measure-Object).Count); containsCreated=$veiculoFound"

$veiculoGet = Invoke-Api -Method 'GET' -Url ("http://localhost:8086/veiculos/$veiculoId") -Body $null -Token $token
$veiculoGetJson = $veiculoGet.Body | ConvertFrom-Json
Add-Result -Name 'Veiculos GET by id' -Method 'GET' -Url ("http://localhost:8086/veiculos/$veiculoId") -BodyObj $null -Response $veiculoGet -Passed (($veiculoGet.Status -eq 200) -and ($veiculoGetJson.id -eq $veiculoId)) -Summary "id=$($veiculoGetJson.id); placa=$($veiculoGetJson.placa)"

$veiculoUpdateBody = [ordered]@{
    tipo = 'SEDA'
    modelo = 'Cronos Validacao Atualizado'
    placa = 'VAL1D27'
    proprietarioId = 4
    empresaId = 1
}
$veiculoUpdate = Invoke-Api -Method 'PUT' -Url ("http://localhost:8086/veiculos/$veiculoId") -Body $veiculoUpdateBody -Token $token
$veiculoUpdateJson = $veiculoUpdate.Body | ConvertFrom-Json
Add-Result -Name 'Veiculos UPDATE' -Method 'PUT' -Url ("http://localhost:8086/veiculos/$veiculoId") -BodyObj $veiculoUpdateBody -Response $veiculoUpdate -Passed (($veiculoUpdate.Status -eq 200) -and ($veiculoUpdateJson.placa -eq 'VAL1D27')) -Summary "updatedPlaca=$($veiculoUpdateJson.placa)"

$veiculoDelete = Invoke-Api -Method 'DELETE' -Url ("http://localhost:8086/veiculos/$veiculoId") -Body $null -Token $token
Add-Result -Name 'Veiculos DELETE' -Method 'DELETE' -Url ("http://localhost:8086/veiculos/$veiculoId") -BodyObj $null -Response $veiculoDelete -Passed ($veiculoDelete.Status -eq 204) -Summary 'deleted with 204'

$vendaSuffix = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$vendaCreateBody = [ordered]@{
    identificacao = "VEN-VAL-$vendaSuffix"
    status = 'ABERTA'
    clienteId = 4
    clienteNomeSnapshot = 'Cliente'
    funcionarioId = 3
    funcionarioNomeSnapshot = 'Vendedor'
    veiculoId = 1
    veiculoPlacaSnapshot = 'ABC1D23'
    empresaId = 1
    itens = @([ordered]@{
        mercadoriaId = 1
        mercadoriaNomeSnapshot = 'Filtro de oleo'
        valorUnitarioSnapshot = 39.9
        quantidade = 1
    })
    servicos = @([ordered]@{
        servicoId = 1
        servicoNomeSnapshot = 'Troca de oleo'
        valorSnapshot = 120.0
    })
}
$vendaCreate = Invoke-Api -Method 'POST' -Url 'http://localhost:8085/vendas' -Body $vendaCreateBody -Token $token
$vendaCreateJson = $vendaCreate.Body | ConvertFrom-Json
$vendaId = $vendaCreateJson.id
Add-Result -Name 'Vendas CREATE' -Method 'POST' -Url 'http://localhost:8085/vendas' -BodyObj $vendaCreateBody -Response $vendaCreate -Passed ($vendaCreate.Status -eq 201 -and $vendaId) -Summary "createdId=$vendaId; identificacao=$($vendaCreateJson.identificacao); valorTotal=$($vendaCreateJson.valorTotal)"

$vendaList = Invoke-Api -Method 'GET' -Url 'http://localhost:8085/vendas?empresaId=1&inicio=2026-01-01&fim=2026-12-31' -Body $null -Token $token
$vendaListJson = $vendaList.Body | ConvertFrom-Json
$vendaFound = (($vendaListJson | Where-Object { $_.id -eq $vendaId } | Measure-Object).Count -eq 1)
Add-Result -Name 'Vendas LIST' -Method 'GET' -Url 'http://localhost:8085/vendas?empresaId=1&inicio=2026-01-01&fim=2026-12-31' -BodyObj $null -Response $vendaList -Passed (($vendaList.Status -eq 200) -and $vendaFound) -Summary "count=$(($vendaListJson | Measure-Object).Count); containsCreated=$vendaFound"

$vendaGet = Invoke-Api -Method 'GET' -Url ("http://localhost:8085/vendas/$vendaId") -Body $null -Token $token
$vendaGetJson = $vendaGet.Body | ConvertFrom-Json
Add-Result -Name 'Vendas GET by id' -Method 'GET' -Url ("http://localhost:8085/vendas/$vendaId") -BodyObj $null -Response $vendaGet -Passed (($vendaGet.Status -eq 200) -and ($vendaGetJson.id -eq $vendaId)) -Summary "id=$($vendaGetJson.id); status=$($vendaGetJson.status); valorTotal=$($vendaGetJson.valorTotal)"

$vendaUpdateBody = [ordered]@{
    identificacao = "VEN-VAL-$vendaSuffix-UPD"
    status = 'FECHADA'
    clienteId = 4
    clienteNomeSnapshot = 'Cliente Premium'
    funcionarioId = 3
    funcionarioNomeSnapshot = 'Vendedor Loja Central'
    veiculoId = 1
    veiculoPlacaSnapshot = 'ABC1D23'
    empresaId = 1
    itens = @([ordered]@{
        mercadoriaId = 1
        mercadoriaNomeSnapshot = 'Filtro de oleo'
        valorUnitarioSnapshot = 39.9
        quantidade = 2
    })
    servicos = @([ordered]@{
        servicoId = 1
        servicoNomeSnapshot = 'Troca de oleo'
        valorSnapshot = 120.0
    })
}
$vendaUpdate = Invoke-Api -Method 'PUT' -Url ("http://localhost:8085/vendas/$vendaId") -Body $vendaUpdateBody -Token $token
$vendaUpdateJson = $vendaUpdate.Body | ConvertFrom-Json
Add-Result -Name 'Vendas UPDATE' -Method 'PUT' -Url ("http://localhost:8085/vendas/$vendaId") -BodyObj $vendaUpdateBody -Response $vendaUpdate -Passed (($vendaUpdate.Status -eq 200) -and ($vendaUpdateJson.status -eq 'FECHADA')) -Summary "updatedStatus=$($vendaUpdateJson.status); valorTotal=$($vendaUpdateJson.valorTotal)"

$vendaDelete = Invoke-Api -Method 'DELETE' -Url ("http://localhost:8085/vendas/$vendaId") -Body $null -Token $token
Add-Result -Name 'Vendas DELETE' -Method 'DELETE' -Url ("http://localhost:8085/vendas/$vendaId") -BodyObj $null -Response $vendaDelete -Passed ($vendaDelete.Status -eq 204) -Summary 'deleted with 204'

$reportPath = Join-Path $PSScriptRoot 'mysql-validation-report.json'
$results | ConvertTo-Json -Depth 10 | Set-Content -Path $reportPath -Encoding UTF8
$results | ConvertTo-Json -Depth 10
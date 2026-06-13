package com.automanager.usuarios.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.automanager.usuarios.dto.UsuarioDto;
import com.automanager.usuarios.dto.UsuarioDto.AuthUserResponse;
import com.automanager.usuarios.dto.UsuarioDto.CredencialResponse;
import com.automanager.usuarios.dto.UsuarioDto.UsuarioRequest;
import com.automanager.usuarios.dto.UsuarioDto.UsuarioResponse;
import com.automanager.usuarios.entity.Credencial;
import com.automanager.usuarios.entity.CredencialCodigoBarra;
import com.automanager.usuarios.entity.CredencialUsuarioSenha;
import com.automanager.usuarios.entity.Documento;
import com.automanager.usuarios.entity.Email;
import com.automanager.usuarios.entity.Endereco;
import com.automanager.usuarios.entity.PerfilUsuario;
import com.automanager.usuarios.entity.Telefone;
import com.automanager.usuarios.entity.Usuario;
import com.automanager.usuarios.exception.BusinessException;
import com.automanager.usuarios.exception.NotFoundException;
import com.automanager.usuarios.repository.CredencialCodigoBarraRepository;
import com.automanager.usuarios.repository.CredencialUsuarioSenhaRepository;
import com.automanager.usuarios.repository.UsuarioRepository;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private static final EnumSet<PerfilUsuario> PERFIS_FUNCIONARIO = EnumSet.of(
        PerfilUsuario.ROLE_ADMIN,
        PerfilUsuario.ROLE_GERENTE,
        PerfilUsuario.ROLE_VENDEDOR
    );

    private final UsuarioRepository usuarioRepository;
    private final CredencialUsuarioSenhaRepository credencialUsuarioSenhaRepository;
    private final CredencialCodigoBarraRepository credencialCodigoBarraRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              CredencialUsuarioSenhaRepository credencialUsuarioSenhaRepository,
                              CredencialCodigoBarraRepository credencialCodigoBarraRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.credencialUsuarioSenhaRepository = credencialUsuarioSenhaRepository;
        this.credencialCodigoBarraRepository = credencialCodigoBarraRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UsuarioResponse criar(UsuarioRequest request) {
        validarCredenciaisUnicas(request, null);
        Usuario usuario = new Usuario();
        aplicar(usuario, request);
        return toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Long empresaId, PerfilUsuario perfil) {
        return usuarioRepository.buscarPorFiltros(empresaId, perfil).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return toResponse(obterEntidade(id));
    }

    @Override
    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = obterEntidade(id);
        validarCredenciaisUnicas(request, id);

        // Flush orphan removals first so unique credential values can be reused in the same update.
        usuario.clearFilhos();
        usuario.setEndereco(null);
        usuarioRepository.saveAndFlush(usuario);

        aplicar(usuario, request);
        return toResponse(usuarioRepository.save(usuario));
    }

    @Override
    public void excluir(Long id) {
        Usuario usuario = obterEntidade(id);
        usuarioRepository.delete(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarClientesPorEmpresa(Long empresaId) {
        return usuarioRepository.buscarPorEmpresaEPerfil(empresaId, PerfilUsuario.ROLE_CLIENTE)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarFuncionariosPorEmpresa(Long empresaId) {
        return usuarioRepository.buscarFuncionariosPorEmpresa(empresaId, PERFIS_FUNCIONARIO)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUserResponse buscarParaAutenticacaoPorNomeUsuario(String nomeUsuario) {
        CredencialUsuarioSenha credencial = credencialUsuarioSenhaRepository.findByNomeUsuarioIgnoreCase(nomeUsuario)
            .orElseThrow(() -> new NotFoundException("Credencial não encontrada para o usuário informado"));
        Usuario usuario = credencial.getUsuario();
        Long codigoBarra = usuario.getCredenciais().stream()
            .filter(CredencialCodigoBarra.class::isInstance)
            .map(CredencialCodigoBarra.class::cast)
            .map(CredencialCodigoBarra::getCodigo)
            .findFirst()
            .orElse(null);
        return new AuthUserResponse(
            usuario.getId(),
            usuario.getEmpresaId(),
            usuario.getNome(),
            usuario.getPerfis(),
            credencial.getNomeUsuario(),
            credencial.getSenha(),
            codigoBarra,
            credencial.isInativo()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUserResponse buscarParaAutenticacaoPorCodigoBarra(Long codigoBarra) {
        CredencialCodigoBarra credencial = credencialCodigoBarraRepository.findByCodigo(codigoBarra)
            .orElseThrow(() -> new NotFoundException("Credencial por código de barras não encontrada"));
        Usuario usuario = credencial.getUsuario();
        CredencialUsuarioSenha senha = usuario.getCredenciais().stream()
            .filter(CredencialUsuarioSenha.class::isInstance)
            .map(CredencialUsuarioSenha.class::cast)
            .findFirst()
            .orElse(null);
        return new AuthUserResponse(
            usuario.getId(),
            usuario.getEmpresaId(),
            usuario.getNome(),
            usuario.getPerfis(),
            senha != null ? senha.getNomeUsuario() : null,
            senha != null ? senha.getSenha() : null,
            credencial.getCodigo(),
            credencial.isInativo()
        );
    }

    private Usuario obterEntidade(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }

    private void aplicar(Usuario usuario, UsuarioRequest request) {
        usuario.setNome(request.nome());
        usuario.setNomeSocial(request.nomeSocial());
        usuario.setEmpresaId(request.empresaId());
        usuario.setPerfis(request.perfis());
        usuario.setEndereco(toEndereco(request.endereco()));

        if (request.telefones() != null) {
            request.telefones().forEach(item -> {
                Telefone telefone = new Telefone();
                telefone.setDdd(item.ddd());
                telefone.setNumero(item.numero());
                usuario.addTelefone(telefone);
            });
        }

        if (request.documentos() != null) {
            request.documentos().forEach(item -> {
                Documento documento = new Documento();
                documento.setTipo(item.tipo());
                documento.setDataEmissao(item.dataEmissao());
                documento.setNumero(item.numero());
                usuario.addDocumento(documento);
            });
        }

        if (request.emails() != null) {
            request.emails().forEach(item -> {
                Email email = new Email();
                email.setEndereco(item.endereco());
                usuario.addEmail(email);
            });
        }

        if (request.credenciaisUsuarioSenha() != null) {
            request.credenciaisUsuarioSenha().forEach(item -> {
                CredencialUsuarioSenha credencial = new CredencialUsuarioSenha();
                credencial.setCriacao(LocalDateTime.now());
                credencial.setInativo(item.inativo());
                credencial.setNomeUsuario(item.nomeUsuario());
                credencial.setSenha(passwordEncoder.encode(item.senha()));
                usuario.addCredencial(credencial);
            });
        }

        if (request.credenciaisCodigoBarra() != null) {
            request.credenciaisCodigoBarra().forEach(item -> {
                CredencialCodigoBarra credencial = new CredencialCodigoBarra();
                credencial.setCriacao(LocalDateTime.now());
                credencial.setInativo(item.inativo());
                credencial.setCodigo(item.codigo());
                usuario.addCredencial(credencial);
            });
        }
    }

    private Endereco toEndereco(UsuarioDto.EnderecoRequest request) {
        if (request == null) {
            return null;
        }
        Endereco endereco = new Endereco();
        endereco.setEstado(request.estado());
        endereco.setCidade(request.cidade());
        endereco.setBairro(request.bairro());
        endereco.setRua(request.rua());
        endereco.setNumero(request.numero());
        endereco.setCodigoPostal(request.codigoPostal());
        endereco.setInformacoesAdicionais(request.informacoesAdicionais());
        return endereco;
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getNomeSocial(),
            usuario.getEmpresaId(),
            usuario.getPerfis(),
            usuario.getEndereco() == null ? null : new UsuarioDto.EnderecoResponse(
                usuario.getEndereco().getId(),
                usuario.getEndereco().getEstado(),
                usuario.getEndereco().getCidade(),
                usuario.getEndereco().getBairro(),
                usuario.getEndereco().getRua(),
                usuario.getEndereco().getNumero(),
                usuario.getEndereco().getCodigoPostal(),
                usuario.getEndereco().getInformacoesAdicionais()
            ),
            usuario.getTelefones().stream()
                .map(item -> new UsuarioDto.TelefoneResponse(item.getId(), item.getDdd(), item.getNumero()))
                .toList(),
            usuario.getDocumentos().stream()
                .map(item -> new UsuarioDto.DocumentoResponse(item.getId(), item.getTipo(), item.getDataEmissao(), item.getNumero()))
                .toList(),
            usuario.getEmails().stream()
                .map(item -> new UsuarioDto.EmailResponse(item.getId(), item.getEndereco()))
                .toList(),
            usuario.getCredenciais().stream().map(this::toCredencialResponse).toList()
        );
    }

    private CredencialResponse toCredencialResponse(Credencial credencial) {
        if (credencial instanceof CredencialUsuarioSenha nomeUsuario) {
            return new CredencialResponse(
                credencial.getId(),
                "USUARIO_SENHA",
                nomeUsuario.getNomeUsuario(),
                null,
                credencial.getCriacao(),
                credencial.getUltimoAcesso(),
                credencial.isInativo()
            );
        }

        CredencialCodigoBarra codigoBarra = (CredencialCodigoBarra) credencial;
        return new CredencialResponse(
            credencial.getId(),
            "CODIGO_BARRA",
            null,
            codigoBarra.getCodigo(),
            credencial.getCriacao(),
            credencial.getUltimoAcesso(),
            credencial.isInativo()
        );
    }

    private void validarCredenciaisUnicas(UsuarioRequest request, Long usuarioAtualId) {
        List<String> conflitos = new ArrayList<>();
        if (request.credenciaisUsuarioSenha() != null) {
            request.credenciaisUsuarioSenha().forEach(item -> credencialUsuarioSenhaRepository
                .findByNomeUsuarioIgnoreCase(item.nomeUsuario())
                .filter(found -> usuarioAtualId == null || !found.getUsuario().getId().equals(usuarioAtualId))
                .ifPresent(found -> conflitos.add("nomeUsuario já cadastrado: " + item.nomeUsuario())));
        }
        if (request.credenciaisCodigoBarra() != null) {
            request.credenciaisCodigoBarra().forEach(item -> credencialCodigoBarraRepository
                .findByCodigo(item.codigo())
                .filter(found -> usuarioAtualId == null || !found.getUsuario().getId().equals(usuarioAtualId))
                .ifPresent(found -> conflitos.add("código de barras já cadastrado: " + item.codigo())));
        }
        if (!conflitos.isEmpty()) {
            throw new BusinessException(String.join("; ", conflitos));
        }
    }
}
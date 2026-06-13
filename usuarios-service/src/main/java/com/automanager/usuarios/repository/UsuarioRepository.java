package com.automanager.usuarios.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.automanager.usuarios.entity.PerfilUsuario;
import com.automanager.usuarios.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("""
        select distinct u
        from Usuario u
        left join u.perfis p
        where (:empresaId is null or u.empresaId = :empresaId)
          and (:perfil is null or p = :perfil)
        """)
    List<Usuario> buscarPorFiltros(@Param("empresaId") Long empresaId, @Param("perfil") PerfilUsuario perfil);

    @Query("""
        select distinct u
        from Usuario u
        join u.perfis p
        where u.empresaId = :empresaId
          and p = :perfil
        """)
    List<Usuario> buscarPorEmpresaEPerfil(@Param("empresaId") Long empresaId, @Param("perfil") PerfilUsuario perfil);

    @Query("""
        select distinct u
        from Usuario u
        join u.perfis p
        where u.empresaId = :empresaId
          and p in :perfis
        """)
    List<Usuario> buscarFuncionariosPorEmpresa(@Param("empresaId") Long empresaId,
                                               @Param("perfis") Collection<PerfilUsuario> perfis);
}
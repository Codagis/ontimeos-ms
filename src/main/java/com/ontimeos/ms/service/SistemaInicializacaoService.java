package com.ontimeos.ms.service;

import com.ontimeos.ms.model.Empresa;
import com.ontimeos.ms.model.Perfil;
import com.ontimeos.ms.model.Permissao;
import com.ontimeos.ms.repository.EmpresaRepository;
import com.ontimeos.ms.repository.PerfilRepository;
import com.ontimeos.ms.repository.PermissaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/**
 * Serviço responsável pela inicialização do sistema.
 * Cria permissões e perfis padrão para cada empresa.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
public class SistemaInicializacaoService implements CommandLineRunner {

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private PermissaoRepository permissaoRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        inicializarSistema();
    }

    private void inicializarSistema() {
        List<Empresa> empresas = empresaRepository.findAll();
        
        for (Empresa empresa : empresas) {
            if (empresa.isActive()) {
                inicializarPermissoesParaEmpresa(empresa);
                inicializarPerfisParaEmpresa(empresa);
            }
        }
    }

    private void inicializarPermissoesParaEmpresa(Empresa empresa) {
        // Verifica se já existem permissões para esta empresa
        if (permissaoRepository.countByEmpresaIdAndAtivoTrueAndDeletedFalse(empresa.getId()) > 0) {
            return; // Já inicializada
        }

        // Permissões de Usuários
        criarPermissao("USUARIOS_READ", "Visualizar usuários", "Usuários", empresa);
        criarPermissao("USUARIOS_CREATE", "Criar usuários", "Usuários", empresa);
        criarPermissao("USUARIOS_UPDATE", "Editar usuários", "Usuários", empresa);
        criarPermissao("USUARIOS_DELETE", "Excluir usuários", "Usuários", empresa);

        // Permissões de Perfis
        criarPermissao("PERFIS_READ", "Visualizar perfis", "Perfis", empresa);
        criarPermissao("PERFIS_CREATE", "Criar perfis", "Perfis", empresa);
        criarPermissao("PERFIS_UPDATE", "Editar perfis", "Perfis", empresa);
        criarPermissao("PERFIS_DELETE", "Excluir perfis", "Perfis", empresa);

        // Permissões de Permissões
        criarPermissao("PERMISSOES_READ", "Visualizar permissões", "Permissões", empresa);
        criarPermissao("PERMISSOES_CREATE", "Criar permissões", "Permissões", empresa);
        criarPermissao("PERMISSOES_UPDATE", "Editar permissões", "Permissões", empresa);
        criarPermissao("PERMISSOES_DELETE", "Excluir permissões", "Permissões", empresa);

        // Permissões de Clientes
        criarPermissao("CLIENTES_READ", "Visualizar clientes", "Clientes", empresa);
        criarPermissao("CLIENTES_CREATE", "Criar clientes", "Clientes", empresa);
        criarPermissao("CLIENTES_UPDATE", "Editar clientes", "Clientes", empresa);
        criarPermissao("CLIENTES_DELETE", "Excluir clientes", "Clientes", empresa);

        // Permissões de Equipamentos
        criarPermissao("EQUIPAMENTOS_READ", "Visualizar equipamentos", "Equipamentos", empresa);
        criarPermissao("EQUIPAMENTOS_CREATE", "Criar equipamentos", "Equipamentos", empresa);
        criarPermissao("EQUIPAMENTOS_UPDATE", "Editar equipamentos", "Equipamentos", empresa);
        criarPermissao("EQUIPAMENTOS_DELETE", "Excluir equipamentos", "Equipamentos", empresa);

        // Permissões de Ordens de Serviço
        criarPermissao("OS_READ", "Visualizar ordens de serviço", "Ordens de Serviço", empresa);
        criarPermissao("OS_CREATE", "Criar ordens de serviço", "Ordens de Serviço", empresa);
        criarPermissao("OS_UPDATE", "Editar ordens de serviço", "Ordens de Serviço", empresa);
        criarPermissao("OS_DELETE", "Excluir ordens de serviço", "Ordens de Serviço", empresa);
        criarPermissao("TECNICO_OS", "Atribuir-se a ordens de serviço", "Ordens de Serviço", empresa);

        // Permissões de Orçamentos
        criarPermissao("ORCAMENTOS_READ", "Visualizar orçamentos", "Orçamentos", empresa);
        criarPermissao("ORCAMENTOS_CREATE", "Criar orçamentos", "Orçamentos", empresa);
        criarPermissao("ORCAMENTOS_UPDATE", "Editar orçamentos", "Orçamentos", empresa);
        criarPermissao("ORCAMENTOS_DELETE", "Excluir orçamentos", "Orçamentos", empresa);

        // Permissões de Relatórios
        criarPermissao("RELATORIOS_READ", "Visualizar relatórios", "Relatórios", empresa);
        criarPermissao("RELATORIOS_EXPORT", "Exportar relatórios", "Relatórios", empresa);

        // Permissões de Configurações
        criarPermissao("CONFIG_READ", "Visualizar configurações", "Configurações", empresa);
        criarPermissao("CONFIG_UPDATE", "Editar configurações", "Configurações", empresa);
    }

    private void inicializarPerfisParaEmpresa(Empresa empresa) {
        // Verifica se já existem perfis para esta empresa
        if (perfilRepository.countByEmpresaIdAndAtivoTrueAndDeletedFalse(empresa.getId()) > 0) {
            return; // Já inicializada
        }

        // Busca todas as permissões da empresa
        List<Permissao> todasPermissoes = permissaoRepository.findByEmpresaIdAndAtivoTrueAndDeletedFalseOrderByCategoriaAscNomeAsc(empresa.getId());

        // Perfil Padrão (todas as permissões)
        Perfil perfilPadrao = criarPerfil("Padrão", "Perfil padrão com todas as permissões", empresa);
        perfilPadrao.setPermissoes(new HashSet<>(todasPermissoes));
        perfilRepository.save(perfilPadrao);
    }

    private Permissao criarPermissao(String chave, String descricao, String categoria, Empresa empresa) {
        Permissao permissao = new Permissao();
        permissao.setNome(descricao);
        permissao.setDescricao(descricao);
        permissao.setChave(chave);
        permissao.setCategoria(categoria);
        permissao.setAtivo(true);
        permissao.setEmpresa(empresa);
        return permissaoRepository.save(permissao);
    }

    private Perfil criarPerfil(String nome, String descricao, Empresa empresa) {
        Perfil perfil = new Perfil();
        perfil.setNome(nome);
        perfil.setDescricao(descricao);
        perfil.setAtivo(true);
        perfil.setEmpresa(empresa);
        return perfil;
    }
}

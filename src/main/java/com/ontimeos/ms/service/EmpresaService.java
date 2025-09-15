package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.EmpresaLoginDTO;
import com.ontimeos.ms.dto.EmpresaRequestDTO;
import com.ontimeos.ms.dto.EmpresaResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.Empresa;
import com.ontimeos.ms.repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service responsável pela lógica de negócio da entidade Empresa.
 * Gerencia operações de CRUD, validações e transformações de dados.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Service
@Transactional
public class EmpresaService {

    @Autowired
    private EmpresaRepository empresaRepository;

    public EmpresaResponseDTO criarEmpresa(EmpresaRequestDTO request) {
        validarDadosEmpresa(request, null);
        
        Empresa empresa = converterParaEntidade(request);
        empresa = empresaRepository.save(empresa);
        
        return converterParaResponseDTO(empresa);
    }

    public EmpresaResponseDTO atualizarEmpresa(Long id, EmpresaRequestDTO request) {
        Empresa empresa = buscarEmpresaPorIdEntidade(id);
        validarDadosEmpresa(request, id);
        
        atualizarDadosEmpresa(empresa, request);
        empresa = empresaRepository.save(empresa);
        
        return converterParaResponseDTO(empresa);
    }

    @Transactional(readOnly = true)
    public EmpresaResponseDTO buscarEmpresaPorId(Long id) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com ID: " + id));
        
        if (empresa.getDeleted()) {
            throw new ResourceNotFoundException("Empresa não encontrada com ID: " + id);
        }
        
        return converterParaResponseDTO(empresa);
    }

    @Transactional(readOnly = true)
    public Empresa buscarEmpresaPorIdEntidade(Long id) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com ID: " + id));
        
        if (empresa.getDeleted()) {
            throw new ResourceNotFoundException("Empresa não encontrada com ID: " + id);
        }
        
        return empresa;
    }

    @Transactional(readOnly = true)
    public EmpresaLoginDTO buscarEmpresaParaLogin(Long id) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com ID: " + id));
        
        if (empresa.getDeleted() || !empresa.getAtivo()) {
            throw new ResourceNotFoundException("Empresa não encontrada ou inativa com ID: " + id);
        }
        
        return converterParaLoginDTO(empresa);
    }

    @Transactional(readOnly = true)
    public Page<EmpresaResponseDTO> listarEmpresas(
            String nomeFantasia, 
            String razaoSocial, 
            String cnpj, 
            String cidade, 
            String estado, 
            Boolean ativo, 
            Pageable pageable) {
        
        Page<Empresa> empresas = empresaRepository.findWithFilters(
            nomeFantasia, razaoSocial, cnpj, cidade, estado, ativo, pageable
        );
        
        return empresas.map(this::converterParaResponseDTO);
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponseDTO> listarEmpresasAtivas() {
        List<Empresa> empresas = empresaRepository.findByAtivoTrueAndDeletedFalse();
        return empresas.stream()
            .map(this::converterParaResponseDTO)
            .collect(Collectors.toList());
    }

    public EmpresaResponseDTO alterarStatusEmpresa(Long id, Boolean ativo) {
        Empresa empresa = buscarEmpresaPorIdEntidade(id);
        empresa.setAtivo(ativo);
        empresa = empresaRepository.save(empresa);
        
        return converterParaResponseDTO(empresa);
    }

    public void removerEmpresa(Long id) {
        Empresa empresa = buscarEmpresaPorIdEntidade(id);
        
        if (!empresa.getUsuarios().isEmpty()) {
            throw new BusinessException("Não é possível remover empresa com usuários vinculados");
        }
        
        empresa.softDelete();
        empresaRepository.save(empresa);
    }

    public EmpresaResponseDTO restaurarEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com ID: " + id));
        
        if (!empresa.getDeleted()) {
            throw new BusinessException("Empresa não está removida");
        }
        
        empresa.restore();
        empresa = empresaRepository.save(empresa);
        
        return converterParaResponseDTO(empresa);
    }

    public EmpresaResponseDTO aplicarTemaPadrao(Long id) {
        Empresa empresa = buscarEmpresaPorIdEntidade(id);
        empresa.aplicarTemaPadrao();
        empresa = empresaRepository.save(empresa);
        
        return converterParaResponseDTO(empresa);
    }

    @Transactional(readOnly = true)
    public Optional<EmpresaResponseDTO> buscarEmpresaPorCnpj(String cnpj) {
        return empresaRepository.findByCnpjAndDeletedFalse(cnpj)
            .map(this::converterParaResponseDTO);
    }

    @Transactional(readOnly = true)
    public Optional<EmpresaResponseDTO> buscarEmpresaPorEmail(String email) {
        return empresaRepository.findByEmailAndDeletedFalse(email)
            .map(this::converterParaResponseDTO);
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponseDTO> listarEmpresasComCustomizacao() {
        List<Empresa> empresas = empresaRepository.findEmpresasComCustomizacao();
        return empresas.stream()
            .map(this::converterParaResponseDTO)
            .collect(Collectors.toList());
    }

    private void validarDadosEmpresa(EmpresaRequestDTO request, Long idExcluir) {
        if (empresaRepository.existsByCnpjAndIdNot(request.cnpj(), idExcluir)) {
            throw new BusinessException("Já existe uma empresa cadastrada com este CNPJ");
        }

        if (empresaRepository.existsByEmailAndIdNot(request.email(), idExcluir)) {
            throw new BusinessException("Já existe uma empresa cadastrada com este email");
        }

        if (!validarCnpj(request.cnpj())) {
            throw new BusinessException("CNPJ inválido");
        }
    }

    private boolean validarCnpj(String cnpj) {
        if (cnpj == null || cnpj.length() != 14) {
            return false;
        }

        cnpj = cnpj.replaceAll("\\D", "");

        if (cnpj.length() != 14) {
            return false;
        }

        if (cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }

        int soma = 0;
        int peso = 2;
        for (int i = 11; i >= 0; i--) {
            soma += Character.getNumericValue(cnpj.charAt(i)) * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int digito1 = 11 - (soma % 11);
        if (digito1 >= 10) digito1 = 0;

        soma = 0;
        peso = 2;
        for (int i = 12; i >= 0; i--) {
            soma += Character.getNumericValue(cnpj.charAt(i)) * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int digito2 = 11 - (soma % 11);
        if (digito2 >= 10) digito2 = 0;

        return Character.getNumericValue(cnpj.charAt(12)) == digito1 &&
               Character.getNumericValue(cnpj.charAt(13)) == digito2;
    }

    private Empresa converterParaEntidade(EmpresaRequestDTO request) {
        Empresa empresa = new Empresa();
        empresa.setRazaoSocial(request.razaoSocial());
        empresa.setNomeFantasia(request.nomeFantasia());
        empresa.setCnpj(request.cnpj());
        empresa.setInscricaoEstadual(request.inscricaoEstadual());
        empresa.setInscricaoMunicipal(request.inscricaoMunicipal());
        empresa.setEmail(request.email());
        empresa.setTelefonePrincipal(request.telefonePrincipal());
        empresa.setTelefoneAdicional(request.telefoneAdicional());
        empresa.setCep(request.cep());
        empresa.setLogradouro(request.logradouro());
        empresa.setNumero(request.numero());
        empresa.setComplemento(request.complemento());
        empresa.setBairro(request.bairro());
        empresa.setCidade(request.cidade());
        empresa.setEstado(request.estado());
        
        empresa.setCorPrimaria(request.corPrimaria() != null ? request.corPrimaria() : "#1976d2");
        empresa.setCorSecundaria(request.corSecundaria() != null ? request.corSecundaria() : "#424242");
        empresa.setCorDestaque(request.corDestaque() != null ? request.corDestaque() : "#ff5722");
        empresa.setCorSucesso(request.corSucesso() != null ? request.corSucesso() : "#4caf50");
        empresa.setCorAviso(request.corAviso() != null ? request.corAviso() : "#ff9800");
        empresa.setCorErro(request.corErro() != null ? request.corErro() : "#f44336");
        
        empresa.setLogo(request.logo());
        empresa.setLogoFavicon(request.logoFavicon());
        empresa.setLogoLogin(request.logoLogin());
        empresa.setTituloSistema(request.tituloSistema() != null ? request.tituloSistema() : "OntimeOS");
        empresa.setDescricaoSistema(request.descricaoSistema());
        empresa.setNomeRodape(request.nomeRodape());
        empresa.setTextoRodape(request.textoRodape());
        empresa.setUrlSite(request.urlSite());
        empresa.setUrlSuporte(request.urlSuporte());
        
        empresa.setMostrarLogoNavbar(request.mostrarLogoNavbar() != null ? request.mostrarLogoNavbar() : true);
        empresa.setMostrarLogoLogin(request.mostrarLogoLogin() != null ? request.mostrarLogoLogin() : true);
        empresa.setMostrarTituloSistema(request.mostrarTituloSistema() != null ? request.mostrarTituloSistema() : true);
        empresa.setMostrarRodape(request.mostrarRodape() != null ? request.mostrarRodape() : true);
        empresa.setTemaEscuro(request.temaEscuro() != null ? request.temaEscuro() : false);
        
        empresa.setObservacoes(request.observacoes());
        empresa.setAtivo(true);
        
        return empresa;
    }

    private void atualizarDadosEmpresa(Empresa empresa, EmpresaRequestDTO request) {
        empresa.setRazaoSocial(request.razaoSocial());
        empresa.setNomeFantasia(request.nomeFantasia());
        empresa.setCnpj(request.cnpj());
        empresa.setInscricaoEstadual(request.inscricaoEstadual());
        empresa.setInscricaoMunicipal(request.inscricaoMunicipal());
        empresa.setEmail(request.email());
        empresa.setTelefonePrincipal(request.telefonePrincipal());
        empresa.setTelefoneAdicional(request.telefoneAdicional());
        empresa.setCep(request.cep());
        empresa.setLogradouro(request.logradouro());
        empresa.setNumero(request.numero());
        empresa.setComplemento(request.complemento());
        empresa.setBairro(request.bairro());
        empresa.setCidade(request.cidade());
        empresa.setEstado(request.estado());
        
        if (request.corPrimaria() != null) empresa.setCorPrimaria(request.corPrimaria());
        if (request.corSecundaria() != null) empresa.setCorSecundaria(request.corSecundaria());
        if (request.corDestaque() != null) empresa.setCorDestaque(request.corDestaque());
        if (request.corSucesso() != null) empresa.setCorSucesso(request.corSucesso());
        if (request.corAviso() != null) empresa.setCorAviso(request.corAviso());
        if (request.corErro() != null) empresa.setCorErro(request.corErro());
        
        if (request.logo() != null) empresa.setLogo(request.logo());
        if (request.logoFavicon() != null) empresa.setLogoFavicon(request.logoFavicon());
        if (request.logoLogin() != null) empresa.setLogoLogin(request.logoLogin());
        if (request.tituloSistema() != null) empresa.setTituloSistema(request.tituloSistema());
        if (request.descricaoSistema() != null) empresa.setDescricaoSistema(request.descricaoSistema());
        if (request.nomeRodape() != null) empresa.setNomeRodape(request.nomeRodape());
        if (request.textoRodape() != null) empresa.setTextoRodape(request.textoRodape());
        if (request.urlSite() != null) empresa.setUrlSite(request.urlSite());
        if (request.urlSuporte() != null) empresa.setUrlSuporte(request.urlSuporte());
        
        if (request.mostrarLogoNavbar() != null) empresa.setMostrarLogoNavbar(request.mostrarLogoNavbar());
        if (request.mostrarLogoLogin() != null) empresa.setMostrarLogoLogin(request.mostrarLogoLogin());
        if (request.mostrarTituloSistema() != null) empresa.setMostrarTituloSistema(request.mostrarTituloSistema());
        if (request.mostrarRodape() != null) empresa.setMostrarRodape(request.mostrarRodape());
        if (request.temaEscuro() != null) empresa.setTemaEscuro(request.temaEscuro());
        
        if (request.observacoes() != null) empresa.setObservacoes(request.observacoes());
    }

    private EmpresaResponseDTO converterParaResponseDTO(Empresa empresa) {
        return new EmpresaResponseDTO(
            empresa.getId(),
            empresa.getRazaoSocial(),
            empresa.getNomeFantasia(),
            empresa.getCnpjFormatado(),
            empresa.getInscricaoEstadual(),
            empresa.getInscricaoMunicipal(),
            empresa.getEmail(),
            empresa.getTelefonePrincipal(),
            empresa.getTelefoneAdicional(),
            empresa.getCepFormatado(),
            empresa.getLogradouro(),
            empresa.getNumero(),
            empresa.getComplemento(),
            empresa.getBairro(),
            empresa.getCidade(),
            empresa.getEstado(),
            empresa.getEnderecoCompleto(),
            empresa.getCorPrimaria(),
            empresa.getCorSecundaria(),
            empresa.getCorDestaque(),
            empresa.getCorSucesso(),
            empresa.getCorAviso(),
            empresa.getCorErro(),
            empresa.getLogo(),
            empresa.getLogoFavicon(),
            empresa.getLogoLogin(),
            empresa.getTituloSistema(),
            empresa.getDescricaoSistema(),
            empresa.getNomeRodape(),
            empresa.getTextoRodape(),
            empresa.getUrlSite(),
            empresa.getUrlSuporte(),
            empresa.getMostrarLogoNavbar(),
            empresa.getMostrarLogoLogin(),
            empresa.getMostrarTituloSistema(),
            empresa.getMostrarRodape(),
            empresa.getTemaEscuro(),
            empresa.temCustomizacaoVisual(),
            empresa.temLogo(),
            empresa.temLogoLogin(),
            empresa.temFavicon(),
            empresa.getObservacoes(),
            empresa.getAtivo(),
            empresa.getCreatedAt(),
            empresa.getUpdatedAt()
        );
    }

    private EmpresaLoginDTO converterParaLoginDTO(Empresa empresa) {
        return new EmpresaLoginDTO(
            empresa.getId(),
            empresa.getNomeFantasia(),
            empresa.getRazaoSocial(),
            empresa.getCnpjFormatado(),
            empresa.getCorPrimaria(),
            empresa.getCorSecundaria(),
            empresa.getCorDestaque(),
            empresa.getCorSucesso(),
            empresa.getCorAviso(),
            empresa.getCorErro(),
            empresa.getLogo(),
            empresa.getLogoFavicon(),
            empresa.getLogoLogin(),
            empresa.getTituloSistema(),
            empresa.getDescricaoSistema(),
            empresa.getMostrarLogoNavbar(),
            empresa.getMostrarLogoLogin(),
            empresa.getMostrarTituloSistema(),
            empresa.getMostrarRodape(),
            empresa.getTemaEscuro(),
            empresa.temCustomizacaoVisual(),
            empresa.temLogo(),
            empresa.temLogoLogin(),
            empresa.temFavicon()
        );
    }
    
    public Object debugEmpresas() {
        try {
            long totalEmpresas = empresaRepository.count();
            
            List<Empresa> todasEmpresas = empresaRepository.findAll();
            
            List<Empresa> empresasNaoDeletadas = todasEmpresas.stream()
                .filter(e -> !Boolean.TRUE.equals(e.getDeleted()))
                .collect(Collectors.toList());
            
            List<Empresa> empresasAtivas = empresasNaoDeletadas.stream()
                .filter(e -> Boolean.TRUE.equals(e.getAtivo()))
                .collect(Collectors.toList());
            
            Pageable pageable = PageRequest.of(0, 10);
            Page<Empresa> empresasComFiltros = empresaRepository.findWithFilters(
                null, null, null, null, null, null, pageable
            );
            
            List<Empresa> empresasSimples = empresaRepository.findByAtivoTrueAndDeletedFalse();
            
            return Map.of(
                "totalEmpresas", totalEmpresas,
                "empresasNaoDeletadas", empresasNaoDeletadas.size(),
                "empresasAtivas", empresasAtivas.size(),
                "empresasComFiltros", empresasComFiltros.getTotalElements(),
                "empresasSimples", empresasSimples.size(),
                "detalhesEmpresas", todasEmpresas.stream().map(e -> Map.of(
                    "id", e.getId(),
                    "nomeFantasia", e.getNomeFantasia(),
                    "razaoSocial", e.getRazaoSocial(),
                    "cnpj", e.getCnpj(),
                    "ativo", e.getAtivo(),
                    "deleted", e.getDeleted(),
                    "createdAt", e.getCreatedAt()
                )).collect(Collectors.toList())
            );
        } catch (Exception e) {
            return Map.of("erro", e.getMessage(), "stackTrace", e.getStackTrace());
        }
    }
}

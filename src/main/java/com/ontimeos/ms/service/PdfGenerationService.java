package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.*;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

/**
 * Service responsável pela geração de relatórios em PDF.
 * Fornece funcionalidades para criar documentos de ordens de serviço e orçamentos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
public class PdfGenerationService {

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Autowired
    private ItemOrcamentoService itemOrcamentoService;

    private String formatarHorasDecimais(Double horasDecimais) {
        if (horasDecimais == null || horasDecimais < 0) {
            return "0h 00m";
        }
        int horas = horasDecimais.intValue();
        int minutos = (int) Math.round((horasDecimais - horas) * 60);
        return String.format("%dh %02dm", horas, minutos);
    }

    public byte[] generateOsReportPdf(OrdemServicoResponseDTO osData) throws Exception {

        for (FotoOSResponseDTO foto : osData.fotos()) {
            if (foto.fotoBase64() != null && !foto.fotoBase64().isBlank()) {
                Path tempFile = Files.createTempFile("foto_os_", ".jpg");
                byte[] decodedBytes = Base64.getDecoder().decode(foto.fotoBase64());
                Files.write(tempFile, decodedBytes);
                String imageUrl = "http://localhost:8080/api/internal/temp-images/" + tempFile.getFileName().toString();
                // foto.setCaminhoTemporario(imageUrl); // Records são imutáveis, não podemos usar setter
                System.out.println("URL da imagem gerada: " + imageUrl);
            }
        }

        Context context = new Context();
        context.setVariable("os", osData);

        double totalHorasDecimal = 0.0;
        if (osData.registrosTempo() != null) {
            totalHorasDecimal = osData.registrosTempo().stream()
                    .filter(rt -> rt.horasTrabalhadas() != null)
                    .mapToDouble(RegistroTempoResponseDTO::horasTrabalhadas)
                    .sum();
        }
        context.setVariable("tempoTotalFormatado", formatarHorasDecimais(totalHorasDecimal));
		
        AssinaturaOSResponseDTO assinatura = osData.assinatura();
        if (assinatura != null) {
            if (assinatura.assinaturaClienteBase64() != null && !assinatura.assinaturaClienteBase64().isBlank()) {
                Path tempFileCliente = Files.createTempFile("assinatura_cliente_", ".png");
                byte[] decodedBytes = Base64.getDecoder().decode(assinatura.assinaturaClienteBase64());
                Files.write(tempFileCliente, decodedBytes);
                String urlAssinaturaCliente = "http://localhost:8080/api/internal/temp-images/" + tempFileCliente.getFileName().toString();
                context.setVariable("urlAssinaturaCliente", urlAssinaturaCliente);
            }

            if (assinatura.assinaturaTecnicoBase64() != null && !assinatura.assinaturaTecnicoBase64().isBlank()) {
                Path tempFileTecnico = Files.createTempFile("assinatura_tecnico_", ".png");
                byte[] decodedBytes = Base64.getDecoder().decode(assinatura.assinaturaTecnicoBase64());
                Files.write(tempFileTecnico, decodedBytes);
                String urlAssinaturaTecnico = "http://localhost:8080/api/internal/temp-images/" + tempFileTecnico.getFileName().toString();
                context.setVariable("urlAssinaturaTecnico", urlAssinaturaTecnico);
            }
        }
        String htmlContent = templateEngine.process("os-report-template", context);
		ByteArrayOutputStream os = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.withHtmlContent(htmlContent, "http://localhost:8080");
        builder.toStream(os);
        builder.run();
        for (FotoOSResponseDTO foto : osData.fotos()) {
            if (foto.caminhoTemporario() != null && foto.caminhoTemporario().startsWith("http")) {
                try {
                    String url = foto.caminhoTemporario();
                    String filename = url.substring(url.lastIndexOf('/') + 1);
                    Path pathToDelete = new File(System.getProperty("java.io.tmpdir"), filename).toPath();
                    Files.deleteIfExists(pathToDelete);
                } catch (Exception e) {
                    System.err.println("Falha ao deletar arquivo temporário: " + e.getMessage());
                }
            }
        }

        return os.toByteArray();
    }

    public byte[] generateOrcamentoReportPdf(OrcamentoResponseDTO orcamentoData) throws Exception {
        Context context = new Context();
        List<ItemOrcamentoResponseDTO> itens = itemOrcamentoService.findItensByOrcamentoId(orcamentoData.id());
        context.setVariable("orcamento", orcamentoData);
        context.setVariable("itens", itens);
        String htmlContent = templateEngine.process("orcamento-report-template", context);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.withHtmlContent(htmlContent, null);
        builder.toStream(os);
        builder.run();
        return os.toByteArray();
    }
}
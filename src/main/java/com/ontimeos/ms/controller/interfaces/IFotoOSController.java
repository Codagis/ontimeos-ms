package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.FotoOSResponseDTO;
import com.ontimeos.ms.dto.FotoOSUploadRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Fotos da OS", description = "Gerenciamento de fotos associadas às ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public interface IFotoOSController {
    
    @Operation(
            summary = "Listar fotos da OS",
            description = "Retorna uma lista de todas as fotos associadas a uma ordem de serviço específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de fotos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FotoOSResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Lista de fotos da OS",
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "ordemServicoId": 1,
                                                    "nomeArquivo": "foto_antes_manutencao.jpg",
                                                    "descricao": "Foto do equipamento antes da manutenção",
                                                    "dataUpload": "2024-01-15T10:30:00",
                                                    "tamanhoArquivo": 1024000,
                                                    "tipoArquivo": "image/jpeg"
                                                }
                                            ]
                                            """
                            )
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<FotoOSResponseDTO>> getFotosByOrdemServico(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId);
    
    @Operation(
            summary = "Upload de foto para a OS",
            description = "Faz upload de uma nova foto para a ordem de serviço especificada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Foto enviada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FotoOSResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos ou arquivo inválido"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            ),
            @ApiResponse(
                    responseCode = "413",
                    description = "Arquivo muito grande"
            )
    })
    @PostMapping
    ResponseEntity<FotoOSResponseDTO> uploadFoto(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados da foto a ser enviada",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FotoOSUploadRequestDTO.class)
                    )
            )
            @RequestBody FotoOSUploadRequestDTO requestDTO);
    
    @Operation(
            summary = "Excluir foto da OS",
            description = "Remove uma foto específica da ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Foto excluída com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Foto não encontrada"
            )
    })
    @DeleteMapping("/{fotoId}")
    ResponseEntity<Void> deleteFoto(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único da foto")
            @PathVariable Long fotoId);
}
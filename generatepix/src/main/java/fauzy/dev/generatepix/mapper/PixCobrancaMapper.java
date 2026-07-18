package fauzy.dev.generatepix.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import fauzy.dev.generatepix.Entity.PixCobranca;
import fauzy.dev.generatepix.dtos.request.CobrancaPixRequestDTO;
import fauzy.dev.generatepix.dtos.response.CobrancaPixResponseDTO;

@Mapper(componentModel = "spring")
public interface PixCobrancaMapper {
 
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "txid", ignore = true)
    @Mapping(target = "codigoCopiaECola", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    PixCobranca paraEntidade(CobrancaPixRequestDTO requestDTO);

    @Mapping(target = "qrCodeBase64", ignore = true)
    @Mapping(target = "expiraEm", ignore = true)
    CobrancaPixResponseDTO paraResponseDTO(PixCobranca entity);
}
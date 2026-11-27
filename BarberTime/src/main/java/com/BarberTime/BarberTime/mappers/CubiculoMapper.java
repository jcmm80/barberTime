package com.BarberTime.BarberTime.mappers;

import com.BarberTime.BarberTime.dto.CubiculoDTO;
import com.BarberTime.BarberTime.entity.Cubiculo;
import com.BarberTime.BarberTime.entity.Peluqueria;
import org.springframework.stereotype.Component;

@Component
public class CubiculoMapper {

    public Cubiculo toEntity(CubiculoDTO.Request request, Peluqueria peluqueria) {
        if (request == null) return null;

        Cubiculo cubiculo = new Cubiculo();
        cubiculo.setCodigo(request.codigo());
        cubiculo.setTipo(request.tipo());
        cubiculo.setTieneEspejo(request.tieneEspejo());
        cubiculo.setTieneLavacabezas(request.tieneLavacabezas());
        cubiculo.setNombre(request.nombre());
        cubiculo.setEstado(request.estado() != null ? request.estado() : "DISPONIBLE"); // Valor por defecto
        cubiculo.setPeluqueria(peluqueria);

        return cubiculo;
    }

    public CubiculoDTO.Response toResponse(Cubiculo cubiculo) {
        if (cubiculo == null) return null;

        Long peluqueriaId = (cubiculo.getPeluqueria() != null) ? cubiculo.getPeluqueria().getId() : null;

        return new CubiculoDTO.Response(
                cubiculo.getId(),
                cubiculo.getCodigo(),
                cubiculo.getTipo(),
                cubiculo.getTieneEspejo(),
                cubiculo.getTieneLavacabezas(),
                cubiculo.getNombre(),
                cubiculo.getEstado(),
                peluqueriaId
        );
    }
}
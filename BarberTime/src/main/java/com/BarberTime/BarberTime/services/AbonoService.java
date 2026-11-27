package com.BarberTime.BarberTime.services;

import com.BarberTime.BarberTime.dto.AbonoDTO;
import java.util.List;

public interface AbonoService {
    AbonoDTO.Response registrarAbono(AbonoDTO.Request request);
    List<AbonoDTO.Response> obtenerPorPrestamo(Long prestamoId);
}
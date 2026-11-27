package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.ProveedorDTO;
import com.BarberTime.BarberTime.entity.Peluqueria;
import com.BarberTime.BarberTime.entity.Proveedor;
import com.BarberTime.BarberTime.mappers.ProveedorMapper;
import com.BarberTime.BarberTime.repository.CompraRepository;
import com.BarberTime.BarberTime.repository.PeluqueriaRepository;
import com.BarberTime.BarberTime.repository.ProveedorRepository;
import com.BarberTime.BarberTime.services.ProveedorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProveedorServiceImpl implements ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final ProveedorMapper proveedorMapper;
    private final CompraRepository compraRepository;

    @Override
    public ProveedorDTO.Response registrarProveedor(ProveedorDTO.Request request) {
        // 1. Buscamos la peluquería asociada
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));

        // 2. Mapeamos el request a la entidad
        Proveedor proveedor = proveedorMapper.toEntity(request);

        // 3. Asignamos la relación
        proveedor.setPeluqueria(peluqueria);

        // 4. Guardamos y retornamos
        return proveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Override
    public ProveedorDTO.Response actualizarProveedor(Long id, ProveedorDTO.Request request) {
        // 1. Buscamos el proveedor existente
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

        // 2. Actualizamos los campos básicos
        proveedor.setNombre(request.nombre());
        proveedor.setNit_documento(request.nit_documento());
        proveedor.setContacto_nombre(request.contacto_nombre());
        proveedor.setEstado(request.estado());

        // 3. Actualizamos la relación con Peluquería si se envía un ID nuevo
        if (request.peluqueriaId() != null) {
            Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                    .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));
            proveedor.setPeluqueria(peluqueria);
        }

        // 4. Guardamos y retornamos
        return proveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Override
    public List<ProveedorDTO.Response> listarProveedores() {
        return proveedorRepository.findAll().stream()
                .map(proveedorMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProveedorDTO.Response obtenerPorId(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
        return proveedorMapper.toResponse(proveedor);
    }


    @Override
    public List<ProveedorDTO.Response> listarPorPeluqueria(Long peluqueriaId) {
        return proveedorRepository.findByPeluqueriaId(peluqueriaId).stream()
                .map(proveedorMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminarProveedor(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + id));

        // Validación real
        if (compraRepository.existsByProveedorId(id)) {
            throw new RuntimeException("No se puede eliminar el proveedor porque tiene compras registradas.");
        }

        proveedorRepository.delete(proveedor);
    }
}
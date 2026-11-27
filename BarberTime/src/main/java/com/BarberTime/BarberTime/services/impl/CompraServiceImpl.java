package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.CompraDTO;
import com.BarberTime.BarberTime.entity.*;
import com.BarberTime.BarberTime.mappers.CompraMapper;
import com.BarberTime.BarberTime.repository.*;
import com.BarberTime.BarberTime.services.CompraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompraServiceImpl implements CompraService {

    private final CompraRepository compraRepository;
    private final ProveedorRepository proveedorRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final ProductoRepository productoRepository;
    private final CompraMapper compraMapper;

// En CompraServiceImpl.java, actualiza el método registrarCompra:

    @Override
    @Transactional
    public CompraDTO.Response registrarCompra(CompraDTO.Request request) {
        Proveedor proveedor = proveedorRepository.findById(request.proveedorId())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));

        Compra compra = Compra.builder()
                .proveedor(proveedor)
                .peluqueria(peluqueria)
                .fecha_compra(LocalDateTime.now()) // Fecha actual
                .estado("REALIZADA") // Estado solicitado
                .estado_pago(request.estado_pago() != null ? request.estado_pago() : "PAGADO")
                .build();

        List<DetalleCompra> detalles = new ArrayList<>();
        double totalCompra = 0.0;

        for (CompraDTO.DetalleCompraRequest detReq : request.detalles()) {
            Producto producto = productoRepository.findById(detReq.productoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado ID: " + detReq.productoId()));

            DetalleCompra detalle = DetalleCompra.builder()
                    .compra(compra)
                    .producto(producto)
                    .cantidad(detReq.cantidad())
                    .precio_compra(detReq.precioCompra()) // Guardamos el precio
                    .build();
            detalles.add(detalle);

            // Calcular total
            totalCompra += (detReq.precioCompra() * detReq.cantidad());

            // Aumentar stock
            producto.setStock(producto.getStock() + detReq.cantidad());
            productoRepository.save(producto);
        }

        compra.setDetalles(detalles);
        compra.setTotal_compra(totalCompra);

        return compraMapper.toResponse(compraRepository.save(compra));
    }

    @Override
    public List<CompraDTO.Response> listarCompras() {
        return compraRepository.findAll().stream()
                .map(compraMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CompraDTO.Response obtenerPorId(Long id) {
        Compra compra = compraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada"));
        return compraMapper.toResponse(compra);
    }
}
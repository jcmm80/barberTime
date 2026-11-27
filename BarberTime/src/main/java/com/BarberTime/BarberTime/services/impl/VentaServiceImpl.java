package com.BarberTime.BarberTime.services.impl;

import com.BarberTime.BarberTime.dto.VentaDTO;
import com.BarberTime.BarberTime.entity.*;
import com.BarberTime.BarberTime.mappers.VentaMapper;
import com.BarberTime.BarberTime.repository.*;
import com.BarberTime.BarberTime.services.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final AtencionRepository atencionRepository;
    private final PeluqueriaRepository peluqueriaRepository;
    private final CajaRepository cajaRepository;
    private final ProductoRepository productoRepository;
    private final VentaMapper ventaMapper;

    @Override
    @Transactional
    public VentaDTO.Response registrarVenta(VentaDTO.Request request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        Peluqueria peluqueria = peluqueriaRepository.findById(request.peluqueriaId())
                .orElseThrow(() -> new RuntimeException("Peluquería no encontrada"));
        Caja caja = cajaRepository.findById(request.cajaId())
                .orElseThrow(() -> new RuntimeException("Caja no encontrada"));

        Atencion atencion = null;
        if (request.atencionId() != null) {
            atencion = atencionRepository.findById(request.atencionId())
                    .orElseThrow(() -> new RuntimeException("Atención no encontrada"));
        }

        Venta venta = Venta.builder()
                .cliente(cliente)
                .atencion(atencion)
                .peluqueria(peluqueria)
                .estado("COMPLETADA")
                .propina_total(request.propina_total())
                .numero_comprobante(request.numero_comprobante())
                .fecha_creacion(LocalDateTime.now())
                .build();

        List<DetalleVenta> detalles = new ArrayList<>();
        double totalPagar = 0.0;

        for (VentaDTO.DetalleVentaRequest detReq : request.detalles()) {
            Producto producto = productoRepository.findById(detReq.productoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (producto.getStock() < detReq.cantidad()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
            }

            DetalleVenta detalle = DetalleVenta.builder()
                    .venta(venta)
                    .producto(producto)
                    .cantidad(detReq.cantidad())
                    .build();
            detalles.add(detalle);

            // Lógica de inventario: Restar stock
            producto.setStock(producto.getStock() - detReq.cantidad());
            productoRepository.save(producto);

            // totalPagar += (producto.getPrecio_venta() * detReq.cantidad());
        }

        venta.setDetalles(detalles);
        venta.setTotal_pagar(totalPagar + (request.propina_total() != null ? request.propina_total() : 0.0));

        // Actualizar los totales de la caja
        caja.setTotal_ventas_productos(caja.getTotal_ventas_productos() + totalPagar);
        caja.setTotal_propinas_recaudadas(caja.getTotal_propinas_recaudadas() + (request.propina_total() != null ? request.propina_total() : 0.0));
        cajaRepository.save(caja);

        return ventaMapper.toResponse(ventaRepository.save(venta));
    }

    @Override
    public List<VentaDTO.Response> listarVentas() {
        return ventaRepository.findAll().stream()
                .map(ventaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VentaDTO.Response obtenerPorId(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
        return ventaMapper.toResponse(venta);
    }

    @Override
    @Transactional
    public void anularVenta(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));

        if(venta.getEstado().equals("ANULADA")) {
            throw new RuntimeException("La venta ya está anulada");
        }

        // Devolver stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }

        venta.setEstado("ANULADA");
        ventaRepository.save(venta);
    }
}
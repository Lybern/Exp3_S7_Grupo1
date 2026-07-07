package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

  @Autowired
  private CarritoService carritoService;

  // Cualquier usuario autenticado puede obtener o crear su propio carrito
  @GetMapping("/usuario/{usuarioId}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CAJERO', 'CLIENTE')")
  @Operation(summary = "Obtener carrito por ID", description = "Devuelve los detalles de un carrito específico según su ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Carrito obtenido exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
      @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true)))
  })
  @SecurityRequirement(name = "bearerAuth")
  public ResponseEntity<Carrito> obtenerCarrito(@PathVariable Long usuarioId) {
    Carrito carrito = carritoService.obtenerOCrearCarrito(usuarioId);
    return ResponseEntity.ok(carrito);
  }

  // Agregar productos al carrito
  @PostMapping("/usuario/{usuarioId}/agregar")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CAJERO', 'CLIENTE')")
  @Operation(summary = "Agregar un nuevo producto al carrito", description = "Agrega un nuevo producto al carrito del usuario y devuelve los detalles del carrito actualizado.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Producto agregado al carrito exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
      @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true)))
  })
  @SecurityRequirement(name = "bearerAuth")
  public ResponseEntity<Carrito> agregarProducto(
      @PathVariable Long usuarioId,
      @RequestParam Long productoId,
      @RequestParam Integer cantidad) {
    Carrito carrito = carritoService.agregarProductoAlCarrito(usuarioId, productoId, cantidad);
    return ResponseEntity.ok(carrito);
  }

  // Eliminar una línea completa del carrito (DetalleCarrito)
  @DeleteMapping("/usuario/{usuarioId}/item/{detalleId}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CAJERO', 'CLIENTE')")
  @Operation(summary = "Eliminar un producto del carrito", description = "Elimina un producto del carrito del usuario según su ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true)))
  })
  @SecurityRequirement(name = "bearerAuth")
  public ResponseEntity<Carrito> eliminarItem(
      @PathVariable Long usuarioId,
      @PathVariable Long detalleId) {
    Carrito carrito = carritoService.eliminarItemDelCarrito(usuarioId, detalleId);
    return ResponseEntity.ok(carrito);
  }

  // Vaciar el carrito por completo
  @DeleteMapping("/usuario/{usuarioId}/vaciar")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CAJERO', 'CLIENTE')")
  @Operation(summary = "Eliminar todos los productos del carrito", description = "Elimina todos los productos del carrito del usuario según su ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Productos eliminados exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true))),
      @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(hidden = true)))
  })
  @SecurityRequirement(name = "bearerAuth")
  public ResponseEntity<Map<String, String>> vaciarCarrito(@PathVariable Long usuarioId) {
    carritoService.vaciarCarrito(usuarioId);
    return ResponseEntity.ok(Map.of("mensaje", "Carrito vaciado correctamente."));
  }
}
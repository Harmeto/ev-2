package cl.patrones.taller.u2.tienda.adapter;

import cl.patrones.taller.u2.bodegaje.domain.Producto;
import cl.patrones.taller.u2.catalogo.domain.Aviso;
import cl.patrones.taller.u2.catalogo.domain.Categoria;

/**
 * Adapter: adapta Producto (bodegaje) a Aviso (catálogo/tienda).
 * Consolida el stock de todas las bodegas y aplica 30% de utilidad al costo.
 */
public class ProductoAvisoAdapter extends Aviso {

    public ProductoAvisoAdapter(Producto producto, Categoria categoria) {
        super(
            producto.getId(),
            producto.getSku(),
            producto.getNombre(),
            Math.round(producto.getCosto() * 1.30),
            producto.getImagen(),
            producto.getStocks().stream().mapToInt(s -> s.getCantidad()).sum(),
            categoria
        );
    }
}

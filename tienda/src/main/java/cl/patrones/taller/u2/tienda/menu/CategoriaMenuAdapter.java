package cl.patrones.taller.u2.tienda.menu;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.tienda.menu.util.Slugger;

/**
 * Adapter: adapta Categoria (catálogo) a la interfaz ItemMenu (tienda),
 * construyendo la jerarquía de hijos a partir del mapa padre->hijos.
 */
public class CategoriaMenuAdapter implements ItemMenu {

    private final Categoria categoria;
    private final List<ItemMenu> hijos;

    public CategoriaMenuAdapter(Categoria categoria, Map<Long, List<Categoria>> porPadre) {
        this.categoria = categoria;
        List<Categoria> childCats = porPadre.getOrDefault(categoria.getId(), List.of());
        this.hijos = childCats.stream()
                .map(c -> (ItemMenu) new CategoriaMenuAdapter(c, porPadre))
                .collect(Collectors.toList());
    }

    @Override
    public String getTexto() {
        return categoria.getNombre();
    }

    @Override
    public String getSlug() {
        return Slugger.toSlug(categoria.getNombre());
    }

    @Override
    public String getEnlace() {
        return "/categoria/" + categoria.getId() + "/" + Slugger.toSlug(categoria.getNombre());
    }

    @Override
    public boolean tieneHijos() {
        return !hijos.isEmpty();
    }

    @Override
    public List<ItemMenu> getHijos() {
        return hijos;
    }
}

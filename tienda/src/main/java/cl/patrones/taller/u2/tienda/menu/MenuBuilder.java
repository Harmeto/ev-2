package cl.patrones.taller.u2.tienda.menu;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cl.patrones.taller.u2.catalogo.domain.Categoria;

public class MenuBuilder {

    public static List<ItemMenu> construir(List<Categoria> categorias) {
        Map<Long, List<Categoria>> porPadre = categorias.stream()
                .filter(c -> c.getPadre() != null)
                .collect(Collectors.groupingBy(c -> c.getPadre().getId()));

        List<ItemMenu> raices = categorias.stream()
                .filter(c -> c.getPadre() == null)
                .map(c -> (ItemMenu) new CategoriaMenuAdapter(c, porPadre))
                .collect(Collectors.toList());

        ItemMenu itemCategorias = new EnlaceMenu("Categorías", "/categoria", "categorias", raices);

        return List.of(
                new EnlaceMenu("Inicio", "/"),
                itemCategorias,
                new EnlaceMenu("Ubicación", "/ubicacion"),
                new EnlaceMenu("Contacto", "/contacto")
        );
    }
}

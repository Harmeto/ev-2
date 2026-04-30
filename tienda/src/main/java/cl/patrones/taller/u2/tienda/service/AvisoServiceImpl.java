package cl.patrones.taller.u2.tienda.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import cl.patrones.taller.u2.bodegaje.service.BodegajeService;
import cl.patrones.taller.u2.catalogo.domain.Aviso;
import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.service.CategoriaService;
import cl.patrones.taller.u2.tienda.adapter.ProductoAvisoAdapter;

@Service
public class AvisoServiceImpl implements AvisoService {

    private final BodegajeService bodegajeService;
    private final CategoriaService categoriaService;

    public AvisoServiceImpl(BodegajeService bodegajeService, CategoriaService categoriaService) {
        this.bodegajeService = bodegajeService;
        this.categoriaService = categoriaService;
    }

    @Override
    public List<Aviso> getAvisos() {
        return bodegajeService.getProductos().stream()
                .map(p -> {
                    Categoria cat = categoriaService.getCategoriaPorSku(p.getSku()).orElse(null);
                    return (Aviso) new ProductoAvisoAdapter(p, cat);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Aviso> getAvisosPorCategoria(Long categoriaId) {
        List<Categoria> todas = categoriaService.getCategorias();
        Set<Long> ids = idsConDescendientes(categoriaId, todas);
        return getAvisos().stream()
                .filter(a -> a.getCategoria() != null && ids.contains(a.getCategoria().getId()))
                .collect(Collectors.toList());
    }

    private Set<Long> idsConDescendientes(Long raizId, List<Categoria> todas) {
        Set<Long> resultado = new HashSet<>();
        resultado.add(raizId);
        boolean huboAmpliacion;
        do {
            huboAmpliacion = false;
            for (Categoria c : todas) {
                if (c.getPadre() != null && resultado.contains(c.getPadre().getId())) {
                    huboAmpliacion |= resultado.add(c.getId());
                }
            }
        } while (huboAmpliacion);
        return resultado;
    }
}

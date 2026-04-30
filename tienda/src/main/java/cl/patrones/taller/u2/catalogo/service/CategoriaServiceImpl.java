package cl.patrones.taller.u2.catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.domain.Clasificacion;
import cl.patrones.taller.u2.catalogo.repository.CategoriaRepository;
import cl.patrones.taller.u2.catalogo.repository.ClasificacionRepository;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository repository;
    private final ClasificacionRepository clasificacionRepository;

    public CategoriaServiceImpl(CategoriaRepository repository,
                                ClasificacionRepository clasificacionRepository) {
        this.repository = repository;
        this.clasificacionRepository = clasificacionRepository;
    }

    @Override
    public List<Categoria> getCategorias() {
        return repository.findAll();
    }

    @Override
    public Optional<Categoria> getCategoriaPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Categoria> getCategoriaPorSku(String sku) {
        return clasificacionRepository.findFirstBySku(sku).map(Clasificacion::getCategoria);
    }
}

package ar.edu.logistica.mscamiones.service;

import ar.edu.logistica.mscamiones.entity.Camion;
import ar.edu.logistica.mscamiones.repository.CamionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CamionService {

    private final CamionRepository camionRepository;

    public List<Camion> listarTodos() {
        return camionRepository.findAll();
    }

    public Optional<Camion> buscarPorId(UUID idCamion) {
        return camionRepository.findById(idCamion);
    }

    public Optional<Camion> buscarPorDominio(String dominio) {
        return camionRepository.findByDominio(dominio);
    }

    public List<Camion> listarPorEstado(Integer idEstado) {
        return camionRepository.findByIdEstado(idEstado);
    }

    public Camion crear(Camion camion) {
        if (camionRepository.existsByDominio(camion.getDominio())) {
            throw new IllegalArgumentException(
                    "Ya existe un camión con el dominio " + camion.getDominio()
            );
        }

        return camionRepository.save(camion);
    }

    public Optional<Camion> actualizar(UUID idCamion, Camion datos) {
        return camionRepository.findById(idCamion).map(existente -> {

            if (!existente.getDominio().equals(datos.getDominio())
                    && camionRepository.existsByDominio(datos.getDominio())) {
                throw new IllegalArgumentException(
                        "Ya existe un camión con el dominio " + datos.getDominio()
                );
            }

            existente.setDominio(datos.getDominio());
            existente.setNombreTransportista(datos.getNombreTransportista());
            existente.setTelefonoTransportista(datos.getTelefonoTransportista());
            existente.setCapacidadPesoKg(datos.getCapacidadPesoKg());
            existente.setCapacidadVolumenM3(datos.getCapacidadVolumenM3());
            existente.setConsumoLitrosKm(datos.getConsumoLitrosKm());
            existente.setCostoTrasladoKm(datos.getCostoTrasladoKm());
            existente.setIdEstado(datos.getIdEstado());

            return camionRepository.save(existente);
        });
    }

    public void eliminar(UUID idCamion) {
        camionRepository.deleteById(idCamion);
    }
}

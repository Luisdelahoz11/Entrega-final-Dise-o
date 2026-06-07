package com.bikeshare.station.service;

import com.bikeshare.station.dao.StationDAO;
import com.bikeshare.station.model.*;
import com.bikeshare.station.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class StationService {

    private final StationDAO dao = new StationDAO();

    public StationResponseDTO create(StationRequestDTO dto) throws SQLException {
        ValidationUtil.validateStation(dto);
        Station s = new Station();
        s.setNombre(dto.getNombre());
        s.setDescripcion(dto.getDescripcion());
        s.setDireccion(dto.getDireccion());
        s.setCiudad(dto.getCiudad());
        s.setLatitud(dto.getLatitud());
        s.setLongitud(dto.getLongitud());
        s.setCapacidadmaxima(dto.getCapacidadmaxima());
        return StationResponseDTO.from(dao.create(s));
    }

    public StationResponseDTO update(Integer id, StationRequestDTO dto) throws SQLException {
        ValidationUtil.validateStation(dto);
        Station s = new Station();
        s.setNombre(dto.getNombre());
        s.setDescripcion(dto.getDescripcion());
        s.setDireccion(dto.getDireccion());
        s.setCiudad(dto.getCiudad());
        s.setLatitud(dto.getLatitud());
        s.setLongitud(dto.getLongitud());
        s.setCapacidadmaxima(dto.getCapacidadmaxima());
        s.setEstado("activa");
        return dao.update(id, s)
                  .map(StationResponseDTO::from)
                  .orElseThrow(() -> new IllegalArgumentException("Estación no encontrada: " + id));
    }

    public boolean delete(Integer id) throws SQLException {
        return dao.delete(id);
    }

    public StationResponseDTO findById(Integer id) throws SQLException {
        return dao.findById(id)
                  .map(StationResponseDTO::from)
                  .orElseThrow(() -> new IllegalArgumentException("Estación no encontrada: " + id));
    }

    public List<StationResponseDTO> findAll() throws SQLException {
        return dao.findAll().stream()
                  .map(StationResponseDTO::from)
                  .collect(Collectors.toList());
    }

    public List<StationResponseDTO> findAllActive() throws SQLException {
        return dao.findAllActive().stream()
                  .map(StationResponseDTO::from)
                  .collect(Collectors.toList());
    }

    public List<StationResponseDTO> findNearby(double lat, double lng, double radiusKm)
            throws SQLException {
        return dao.findNearby(lat, lng, radiusKm).stream()
                  .map(StationResponseDTO::from)
                  .collect(Collectors.toList());
    }

    public StationResponseDTO getAvailability(Integer id) throws SQLException {
        return findById(id);
    }
}
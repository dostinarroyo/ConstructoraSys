package com.constructora.modulos.reportes.aplicacion;

import com.constructora.modulos.reportes.dominio.CentroReportes.Indicador;

import java.util.List;
import java.util.Optional;

public interface ExplicarIndicadores {
    Optional<String> explicar(List<Indicador> indicadores);
}

package com.M.Dialisis.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.M.Dialisis.model.Historial;
import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.Paciente;

public class HistorialTest {

    @Test
    @DisplayName("Constructor vacío crea un historial con valores por defecto")
    public void constructorVacio_SinParametros_ValoresPorDefecto() {
        //arrange y act
        Historial historial = new Historial();

        //assert
        assertNull(historial.getIdSesion());
        assertNull(historial.getFecha());
        assertEquals(0, historial.getDuracion());
        assertNull(historial.getGraficasEvolucion());
        assertNull(historial.getResponsableInterrupcion());
        assertNull(historial.getPaciente());
        assertNull(historial.getMaquinaDialisis());
    }

    @Test
    @DisplayName("Constructor con parámetros inicializa correctamente los datos de la sesión")
    public void constructorParametros_DatosValidos_AsignaAtributos() {
        //arrange
        String fecha = "2026-12-14";
        int duracion = 240;
        String graficas = "PRU: 72% | Kt/V: 1.40";
        String responsable = "NINGUNO";

        //act
        Historial historial = new Historial(fecha, duracion, graficas, responsable);

        //assert
        assertEquals("2026-12-14", historial.getFecha());
        assertEquals(240, historial.getDuracion());
        assertEquals("PRU: 72% | Kt/V: 1.40", historial.getGraficasEvolucion());
        assertEquals("NINGUNO", historial.getResponsableInterrupcion());
    }

    @Test
    @DisplayName("Setters y Getters modifican y devuelven correctamente atributos y relaciones")
    public void settersYGetters_NuevosValores_ActualizaCorrectamente() {
        //arrange
        Historial historial = new Historial();
        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");
        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setId("MAQ-01");

        //act
        historial.setIdSesion(10L);
        historial.setFecha("2026-12-15");
        historial.setDuracion(180);
        historial.setGraficasEvolucion("PRU: 68%");
        historial.setResponsableInterrupcion("MEDICO");
        historial.setPaciente(paciente);
        historial.setMaquinaDialisis(maquina);

        //assert
        assertEquals(10L, historial.getIdSesion());
        assertEquals("2026-12-15", historial.getFecha());
        assertEquals(180, historial.getDuracion());
        assertEquals("PRU: 68%", historial.getGraficasEvolucion());
        assertEquals("MEDICO", historial.getResponsableInterrupcion());
        assertEquals("12345678A", historial.getPaciente().getDni());
        assertEquals("MAQ-01", historial.getMaquinaDialisis().getId());
    }
}
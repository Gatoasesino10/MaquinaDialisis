package com.M.Dialisis.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.Tecnico;

public class TecnicoTest {

    @Test
    @DisplayName("Constructor vacío crea un técnico con valores por defecto")
    public void constructorVacio_SinParametros_ValoresPorDefecto() {
        //arrange & act
        Tecnico tecnico = new Tecnico();

        //assert
        assertNull(tecnico.getId());
        assertNull(tecnico.getIdMaquinaAsignada());
        assertFalse(tecnico.isEstadoVia());
        assertFalse(tecnico.isAlimentacionOk());
        assertNull(tecnico.getMaquinas());
    }

    @Test
    @DisplayName("Constructor con parámetros inicializa correctamente todos los atributos")
    public void constructorParametros_DatosValidos_AsignaAtributos() {
        //arrange
        String id = "TEC-01";
        String idMaquina = "MAQ-01";

        //act
        Tecnico tecnico = new Tecnico(id, idMaquina, true, true);

        //assert
        assertEquals("TEC-01", tecnico.getId());
        assertEquals("MAQ-01", tecnico.getIdMaquinaAsignada());
        assertTrue(tecnico.isEstadoVia());
        assertTrue(tecnico.isAlimentacionOk());
    }

    @Test
    @DisplayName("Setters y Getters modifican y devuelven correctamente atributos y lista de máquinas")
    public void settersYGetters_NuevosValores_ActualizaCorrectamente() {
        //arrange
        Tecnico tecnico = new Tecnico();
        List<MaquinaDialisis> maquinas = new ArrayList<>();
        maquinas.add(new MaquinaDialisis());

        //act
        tecnico.setId("TEC-02");
        tecnico.setIdMaquinaAsignada("MAQ-02");
        tecnico.setEstadoVia(true);
        tecnico.setAlimentacionOk(false);
        tecnico.setMaquinas(maquinas);

        //assert
        assertEquals("TEC-02", tecnico.getId());
        assertEquals("MAQ-02", tecnico.getIdMaquinaAsignada());
        assertTrue(tecnico.isEstadoVia());
        assertFalse(tecnico.isAlimentacionOk());
        assertEquals(1, tecnico.getMaquinas().size());
    }
}
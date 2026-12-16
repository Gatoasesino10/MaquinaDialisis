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
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PersonalSanitario;

public class PersonalSanitarioTest {

    @Test
    @DisplayName("Constructor vacío inicializa los valores por defecto esperados")
    public void constructorVacio_SinParametros_ValoresPorDefecto() {
        //arrange
        PersonalSanitario personal;

        //act
        personal = new PersonalSanitario();

        //assert
        assertNull(personal.getId());
        assertEquals(0.0f, personal.getUltimaTemperatura());
        assertFalse(personal.isAireDetectado());
        assertFalse(personal.isDialisisActiva());
        assertFalse(personal.isAmbulanciaEnCamino());
        assertNull(personal.getPacientes());
        assertNull(personal.getMaquinas());
    }

    @Test
    @DisplayName("Constructor con parámetros inicializa correctamente todos los atributos")
    public void constructorParametros_DatosValidos_AsignaAtributos() {
        //arrange
        String id = "MED-01";
        Float ultimaTemperatura = 36.8f;
        Boolean aireDetectado = true;
        Boolean dialisisActiva = true;
        Boolean ambulanciaEnCamino = false;

        //act
        PersonalSanitario personal = new PersonalSanitario(
                id, ultimaTemperatura, aireDetectado, dialisisActiva, ambulanciaEnCamino);

        //assert
        assertEquals("MED-01", personal.getId());
        assertEquals(36.8f, personal.getUltimaTemperatura());
        assertTrue(personal.isAireDetectado());
        assertTrue(personal.isDialisisActiva());
        assertFalse(personal.isAmbulanciaEnCamino());
    }

    @Test
    @DisplayName("Setters y Getters modifican y devuelven atributos y listas de relaciones")
    public void settersYGetters_NuevosValores_ActualizaCorrectamente() {
        //arrange
        PersonalSanitario personal = new PersonalSanitario();
        List<Paciente> pacientes = new ArrayList<>();
        pacientes.add(new Paciente());
        List<MaquinaDialisis> maquinas = new ArrayList<>();
        maquinas.add(new MaquinaDialisis());

        //act
        personal.setId("MED-02");
        personal.setUltimaTemperatura(37.5f);
        personal.setAireDetectado(false);
        personal.setDialisisActiva(true);
        personal.setAmbulanciaEnCamino(true);
        personal.setPacientes(pacientes);
        personal.setMaquinas(maquinas);

        //assert
        assertEquals("MED-02", personal.getId());
        assertEquals(37.5f, personal.getUltimaTemperatura());
        assertFalse(personal.isAireDetectado());
        assertTrue(personal.isDialisisActiva());
        assertTrue(personal.isAmbulanciaEnCamino());
        assertEquals(1, personal.getPacientes().size());
        assertEquals(1, personal.getMaquinas().size());
    }
}
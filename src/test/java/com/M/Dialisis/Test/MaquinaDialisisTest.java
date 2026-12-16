package com.M.Dialisis.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.M.Dialisis.model.Historial;
import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PersonalSanitario;
import com.M.Dialisis.model.Tecnico;

public class MaquinaDialisisTest {

    @Test
    @DisplayName("Constructor vacío crea una máquina con valores por defecto")
    public void constructorVacio_SinParametros_ValoresPorDefecto() {
        //arrange
        MaquinaDialisis maquina;

        //act
        maquina = new MaquinaDialisis();

        //assert
        assertNull(maquina.getId());
        assertFalse(maquina.isEstadoVia());
        assertFalse(maquina.isAlimentacionOk());
        assertEquals(0, maquina.getNivelAgua());
        assertEquals(0.0f, maquina.getTemperatura());
        assertEquals(0, maquina.getFlujoSanguineo());
        assertFalse(maquina.isAireDetectado());
        assertFalse(maquina.isEnFuncionamiento());
        assertNull(maquina.getPaciente());
        assertNull(maquina.getPersonalSanitario());
        assertNull(maquina.getTecnico());
        assertNull(maquina.getHistoriales());
    }

    @Test
    @DisplayName("Constructor con parámetros inicializa correctamente todos los sensores y estados")
    public void constructorParametros_DatosValidos_AsignaAtributos() {
        //arrange
        String id = "MAQ-01";
        boolean estadoVia = true;
        boolean alimentacionOk = true;
        int nivelAgua = 85;
        float temperatura = 36.5f;
        int flujoSanguineo = 300;
        boolean aireDetectado = false;
        boolean enFuncionamiento = true;

        //act
        MaquinaDialisis maquina = new MaquinaDialisis(
                id, estadoVia, alimentacionOk, nivelAgua,
                temperatura, flujoSanguineo, aireDetectado, enFuncionamiento);

        //assert
        assertEquals("MAQ-01", maquina.getId());
        assertTrue(maquina.isEstadoVia());
        assertTrue(maquina.isAlimentacionOk());
        assertEquals(85, maquina.getNivelAgua());
        assertEquals(36.5f, maquina.getTemperatura());
        assertEquals(300, maquina.getFlujoSanguineo());
        assertFalse(maquina.isAireDetectado());
        assertTrue(maquina.isEnFuncionamiento());
    }

    @Test
    @DisplayName("Setters y Getters modifican y devuelven atributos y relaciones correctamente")
    public void settersYGetters_NuevosValores_ActualizaCorrectamente() {
        //arrange
        MaquinaDialisis maquina = new MaquinaDialisis();
        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");
        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");
        Tecnico tecnico = new Tecnico();
        tecnico.setId("TEC-01");
        List<Historial> historiales = new ArrayList<>();
        historiales.add(new Historial());

        //act
        maquina.setId("MAQ-02");
        maquina.setEstadoVia(true);
        maquina.setAlimentacionOk(false);
        maquina.setNivelAgua(50);
        maquina.setTemperatura(37.2f);
        maquina.setFlujoSanguineo(250);
        maquina.setAireDetectado(true);
        maquina.setEnFuncionamiento(false);
        maquina.setPaciente(paciente);
        maquina.setPersonalSanitario(personal);
        maquina.setTecnico(tecnico);
        maquina.setHistoriales(historiales);

        //assert
        assertEquals("MAQ-02", maquina.getId());
        assertTrue(maquina.isEstadoVia());
        assertFalse(maquina.isAlimentacionOk());
        assertEquals(50, maquina.getNivelAgua());
        assertEquals(37.2f, maquina.getTemperatura());
        assertEquals(250, maquina.getFlujoSanguineo());
        assertTrue(maquina.isAireDetectado());
        assertFalse(maquina.isEnFuncionamiento());
        assertEquals("12345678A", maquina.getPaciente().getDni());
        assertEquals("MED-01", maquina.getPersonalSanitario().getId());
        assertEquals("TEC-01", maquina.getTecnico().getId());
        assertEquals(1, maquina.getHistoriales().size());
    }
}

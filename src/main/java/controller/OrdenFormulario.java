package controller;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos de entrada del formulario web de orden. */
public class OrdenFormulario {
    @Min(value=1,message="Indica un paciente válido.")
    private int idPaciente;
    @Min(value=1,message="Indica un médico válido.")
    private int idMedico;
    @NotBlank(message="Indica el tipo de examen.")
    @Size(max=100,message="Máximo 100 caracteres.")
    private String tipoExamen;

    public int getIdPaciente(){return idPaciente;}
    public void setIdPaciente(int idPaciente){this.idPaciente=idPaciente;}
    public int getIdMedico(){return idMedico;}
    public void setIdMedico(int idMedico){this.idMedico=idMedico;}
    public String getTipoExamen(){return tipoExamen;}
    public void setTipoExamen(String tipoExamen){this.tipoExamen=tipoExamen;}
}


// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.service;

import java.util.LinkedHashMap;
import java.util.Map;

//Añadido nuevo para #65: lleva todos los errores del formulario, cada uno con su campo
public class FormularioException extends IllegalArgumentException
{

  private final transient Map<String, String> errores;

  public FormularioException(Map<String, String> errores)
  {
    // el mensaje es el del primer error
    super(errores.values().iterator().next());
    this.errores = new LinkedHashMap<>(errores);
  }

  public Map<String, String> getErrores()
  {
    return new LinkedHashMap<>(errores);
  }
}

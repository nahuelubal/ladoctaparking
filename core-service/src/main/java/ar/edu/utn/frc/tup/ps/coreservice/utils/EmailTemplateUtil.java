package ar.edu.utn.frc.tup.ps.coreservice.utils;

public class EmailTemplateUtil {

    public static String plantillaLaDocta(String titulo, String descripcion, String contenidoHTML) {

        return """
        <table style="max-width: 580px; margin: auto; padding: 25px;
                      font-family: Arial, sans-serif; background-color: #ffffff;
                      border-radius: 12px; border: 1px solid #dce3eb;">
            
            <tr>
                <td style="text-align: center;">
                    <h2 style="color:#1565c0; margin-bottom: 5px;">%s</h2>
                    <p style="color:#555; font-size: 14px; margin-top: 0;">%s</p>
                    <hr style="border:none; border-top:1px solid #e5e5e5; margin: 20px 0;">
                </td>
            </tr>

            <tr>
                <td>
                    %s
                </td>
            </tr>

            <tr>
                <td style="text-align:center; padding-top: 30px;">
                    <p style="font-size: 11px; color:#888;">
                        Este mensaje fue enviado automáticamente por La Docta Parking.
                        Por favor, no respondas este correo.
                    </p>
                </td>
            </tr>

        </table>
        """.formatted(titulo, descripcion, contenidoHTML);
    }
}

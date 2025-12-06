package ar.edu.utn.frc.tup.ps.coreservice.utils;

public class EmailTemplateUtil {

    public static String plantillaLaDocta(
            String titulo,
            String mensajePrincipal,
            String contenidoHtml
    ) {
        return """
            <!doctype html>
            <html lang="es">
            <head>
              <meta charset="UTF-8" />
              <title>%s</title>
            </head>
            <body style="font-family: Arial, sans-serif; background-color:#f5f5f5; margin:0; padding:0;">
              <div style="max-width:600px; margin:20px auto; background-color:#ffffff; border-radius:8px; box-shadow:0 2px 6px rgba(0,0,0,0.08); overflow:hidden;">
                
                <div style="background:linear-gradient(90deg,#0d47a1,#1976d2); color:#fff; padding:16px 24px;">
                  <h2 style="margin:0; font-size:20px;">La Docta Parking</h2>
                  <p style="margin:4px 0 0; font-size:14px;">%s</p>
                </div>

                <div style="padding:24px; color:#333; font-size:14px; line-height:1.6;">
                  %s
                </div>

                <div style="padding:16px 24px; background-color:#fafafa; font-size:12px; color:#666;">
                  <p style="margin:0;">Este es un mensaje automático, por favor no responder.</p>
                  <p style="margin:4px 0 0;">© %s La Docta Parking</p>
                </div>
              </div>
            </body>
            </html>
            """.formatted(
                safe(titulo),
                safe(mensajePrincipal),
                contenidoHtml,
                java.time.Year.now().toString()
        );
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}

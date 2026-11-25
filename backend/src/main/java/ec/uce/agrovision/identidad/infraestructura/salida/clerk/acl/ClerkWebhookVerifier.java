package ec.uce.agrovision.identidad.infraestructura.salida.clerk.acl;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class ClerkWebhookVerifier {
    private final byte[] secreto;
    private final Clock reloj;

    public ClerkWebhookVerifier(String secreto, Clock reloj) {
        this.secreto = secreto.isBlank() ? null : Base64.getDecoder().decode(
                secreto.startsWith("whsec_") ? secreto.substring(6) : secreto);
        this.reloj = reloj;
    }

    public boolean disponible() {
        return secreto != null;
    }

    public boolean verificar(String id, String tiempo, String firmas, byte[] cuerpo) {
        if (secreto == null || id == null || tiempo == null || firmas == null) return false;
        try {
            long instante = Long.parseLong(tiempo);
            long ahora = reloj.instant().getEpochSecond();
            if (instante < ahora - 300 || instante > ahora + 300) return false;

            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto, "HmacSHA256"));
            mac.update((id + "." + tiempo + ".").getBytes(StandardCharsets.UTF_8));
            byte[] esperada = mac.doFinal(cuerpo);
            for (var firma : firmas.split(" ")) {
                if (!firma.startsWith("v1,")) continue;
                try {
                    if (MessageDigest.isEqual(esperada, Base64.getDecoder().decode(firma.substring(3)))) return true;
                } catch (IllegalArgumentException invalida) {
                    // Otra firma puede ser válida durante la rotación de la clave.
                }
            }
            return false;
        } catch (GeneralSecurityException | NumberFormatException invalida) {
            return false;
        }
    }
}

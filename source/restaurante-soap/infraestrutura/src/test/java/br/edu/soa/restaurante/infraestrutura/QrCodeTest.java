// Finalidade: Verificar os cenários desta etapa por asserções automatizadas.
package br.edu.soa.restaurante.infraestrutura;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import br.edu.soa.restaurante.aplicacao.Falha;

class QrCodeTest {
    // Cenário: qr contem url real enao cardapio.
    @Test void qrContemUrlRealENaoCardapio() throws Exception {
        var img=ImageIO.read(new ByteArrayInputStream(QrCode.gerar("https://restaurante.exemplo/restaurante",2)));
        var texto=new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(img)))).getText();
        assertEquals("https://restaurante.exemplo/restaurante/cardapio/index.html?mesa=2",texto);
    }
    // Cenário: rejeita configuracao invalida.
    @Test void rejeitaConfiguracaoInvalida() {
        assertThrows(Falha.class,() -> QrCode.gerar(null,2));assertThrows(Falha.class,() -> QrCode.gerar("file:///segredo",2));assertThrows(Falha.class,() -> QrCode.gerar("https://exemplo.org",0));
    }
}

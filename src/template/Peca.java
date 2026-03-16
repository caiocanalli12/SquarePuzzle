package template;

import br.com.davidbuzatto.jsge.core.engine.EngineFrame;
import br.com.davidbuzatto.jsge.geom.Rectangle;
import br.com.davidbuzatto.jsge.image.Image;
import br.com.davidbuzatto.jsge.math.Vector2;
import java.awt.Color;

/**
 *
 * @author bv3043177
 */
public class Peca {

    private Vector2 pos;
    private double tamanho;
    private int valor;
    private Color cor;
    private Image imagem;

    public Peca(double x, double y, double tamanho, int valor, Image imagem) {

        this.pos = new Vector2(x, y);
        this.tamanho = tamanho;
        this.valor = valor;
        this.imagem = imagem;
    }

    public void desenhar(EngineFrame e, int tamanhoGrade) {
        
        e.drawImage(
                imagem,
                new Rectangle(valor % tamanhoGrade * tamanho, valor / tamanhoGrade * tamanho, tamanho, tamanho),
                new Rectangle(pos.x, pos.y, tamanho, tamanho),
                EngineFrame.WHITE
        );
        
        e.drawRectangle(
                pos.x,
                pos.y,
                tamanho,
                tamanho,
                EngineFrame.BLACK
        );

        String texto = String.valueOf(valor + 1);
        double posXTexto = pos.x + 10;
        double posYTexto = pos.y + 10;

        e.drawText(
                texto, 
                posXTexto, 
                posYTexto, 
                20, 
                EngineFrame.RED
        );
    }

    public int getValor() {

        return valor;
    }

    public void setPos(double x, double y) {
        pos.x = x;
        pos.y = y;
    }

    public boolean intercepta(int x, int y) {
        return x >= pos.x && x <= pos.x + tamanho
                && y >= pos.y && y <= pos.y + tamanho;
    }
}

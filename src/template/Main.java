package template;

import br.com.davidbuzatto.jsge.core.engine.EngineFrame;
import br.com.davidbuzatto.jsge.core.utils.CoreUtils;
import br.com.davidbuzatto.jsge.core.utils.DrawingUtils;
import br.com.davidbuzatto.jsge.geom.Rectangle;
import br.com.davidbuzatto.jsge.image.Image;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class Main extends EngineFrame {

    private static final int TAMANHO = 3;
    private Peca[][] grade;
    private double tamanhoPeca;
    private Image imagemPeca;

    private Image logo;

    private List<int[]> rotaSolucao;
    private HashSet<String> visitados;

    private int passoAtual = 0;
    private boolean resolvendo = false;

    private int movimentosExecutados = 0;
    private int movimentosTotais = 0;

    private double tempoPasso = 0;
    private double delayPasso = 0.04;

    private boolean venceu = false;

    public Main() {

        super(700, 600, "Quebra-Cabeça", 120, true);
    }

    @Override
    public void create() {

        grade = new Peca[TAMANHO][TAMANHO];
        tamanhoPeca = 600 / TAMANHO;
        imagemPeca = loadImage("resources/images/imagem.png");

        rotaSolucao = new ArrayList<>();
        visitados = new HashSet<>();

        for (int i = 0; i < TAMANHO; i++) {

            for (int j = 0; j < TAMANHO; j++) {

                grade[i][j] = new Peca(
                        j * tamanhoPeca,
                        i * tamanhoPeca,
                        tamanhoPeca,
                        i * TAMANHO + j,
                        imagemPeca
                );
            }
        }

        grade[TAMANHO - 1][TAMANHO - 1] = null;
    }

    @Override
    public void update(double delta) {

        if (resolvendo) {

            tempoPasso += delta;

            if (tempoPasso >= delayPasso) {

                tempoPasso = 0;

                if (passoAtual < rotaSolucao.size()) {

                    int[] p = rotaSolucao.get(passoAtual);

                    realizarMovimentoVazio(p[0], p[1]);

                    passoAtual++;
                    movimentosExecutados++;

                } else {
                    resolvendo = false;
                }

            }

            return;
        }

        if (isMouseButtonPressed(MOUSE_BUTTON_LEFT)) {

            int mx = getMouseX();
            int my = getMouseY();

            if (mx < 600) {
                for (int i = 0; i < TAMANHO; i++) {
                    for (int j = 0; j < TAMANHO; j++) {
                        if (grade[i][j] != null) {
                            if (grade[i][j].intercepta(mx, my)) {
                                moverPeca(i, j);
                            }
                        }
                    }
                }
            } else {
                if (mx >= 610 && mx <= 690) {
                    if (my >= 50 && my <= 100) {
                        embaralhar();
                    } else if (my >= 120 && my <= 170) {
                        reiniciar();
                    } else if (my >= 190 && my <= 240) {
                        iniciarBacktracking();
                    }
                }
            }
        }
    }

    @Override
    public void draw() {
        clearBackground(WHITE);

        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                if (grade[i][j] != null) {
                    grade[i][j].desenhar(this, TAMANHO);
                }
            }
        }

        fillRectangle(600, 0, 100, 600, WHITE);
        drawLine(600, 0, 600, 600, BLACK);

        fillRectangle(610, 50, 80, 50, RED);
        drawText("SHUFFLE", 622, 72, 14, BLACK);

        fillRectangle(610, 120, 80, 50, RED);
        drawText("RESET", 630, 142, 14, BLACK);

        fillRectangle(610, 190, 80, 50, RED);
        drawText("SOLVE", 630, 212, 14, BLACK);

        drawText(String.format("%02d/%02d", movimentosExecutados, movimentosTotais), 620, 270, 20, BLACK);

        if (venceu) {
            drawText("WIN!", 605, 310, 20, GREEN);
            movimentosExecutados = 0;
            movimentosTotais = 0;
        }
    }

    private void moverPeca(int lin, int col) {

        int[] vizLin = {-1, 0, 1, 0};
        int[] vizCol = {0, 1, 0, -1};

        for (int i = 0; i < 4; i++) {

            int linAt = lin + vizLin[i];
            int colAt = col + vizCol[i];

            if (linAt >= 0 && linAt < TAMANHO && colAt >= 0 && colAt < TAMANHO) {

                if (grade[linAt][colAt] == null) {

                    grade[linAt][colAt] = grade[lin][col];
                    grade[lin][col] = null;

                    movimentosExecutados++;

                    recalcularPosicoes();

                    venceu = verificarVitoria();

                    break;
                }
            }
        }
    }

    private void recalcularPosicoes() {

        for (int i = 0; i < TAMANHO; i++) {

            for (int j = 0; j < TAMANHO; j++) {

                if (grade[i][j] != null) {
                    grade[i][j].setPos(j * tamanhoPeca, i * tamanhoPeca);
                }
            }
        }
    }

    private void reiniciar() {
        create();
        movimentosExecutados = 0;
        movimentosTotais = 0;
        venceu = false;
    }

    private void embaralhar() {
        for (int i = 0; i < 1000; i++) {    //numero alto de movimentos para embaralhar top
            int linVazia = -1;
            int colVazia = -1;

            for (int r = 0; r < TAMANHO; r++) { //localiza onde está o espaço vazio
                for (int c = 0; c < TAMANHO; c++) {
                    if (grade[r][c] == null) {
                        linVazia = r;
                        colVazia = c;
                    }
                }
            }

            int[][] dirs = {
                {-1, 0}, //cima
                {1, 0}, //baixo
                {0, -1}, //esquerda
                {0, 1} //direita
            };

            int[] d = dirs[(int) (Math.random() * 4)];  //escolhe uma das 4 direções aleatoriamente

            //posição da peça vizinha a mover para o buraco
            int nl = linVazia + d[0];
            int nc = colVazia + d[1];

            ///verifica se essa posição vizinha e válida
            if (nl >= 0 && nl < TAMANHO && nc >= 0 && nc < TAMANHO) {
                grade[linVazia][colVazia] = grade[nl][nc];
                grade[nl][nc] = null;                           //move a peca e define a posição onde a peça estava como o novo vazio
            }
        }
        recalcularPosicoes();
        movimentosExecutados = 0;
        movimentosTotais = 0;
        venceu = false;
    }

    private boolean verificarVitoria() {

        int valorEsperado = 0;

        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {

                if (i == TAMANHO - 1 && j == TAMANHO - 1) {
                    return grade[i][j] == null;
                }

                if (grade[i][j] == null || grade[i][j].getValor() != valorEsperado) {
                    return false;
                }

                valorEsperado++;

            }
        }

        return true;
    }

    private String lerEstadoAtual() {

        char[] c = new char[9];

        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {

                if (grade[i][j] == null) {
                    c[i * 3 + j] = '8';
                } else {
                    c[i * 3 + j] = (char) (grade[i][j].getValor() + '0');
                }

            }
        }

        return new String(c);
    }

    private String trocar(String s, int l1, int c1, int l2, int c2) {

        char[] a = s.toCharArray();

        int p1 = l1 * 3 + c1;
        int p2 = l2 * 3 + c2;

        char t = a[p1];
        a[p1] = a[p2];
        a[p2] = t;

        return new String(a);
    }

    private boolean executarBacktracking(String estado, int lv, int cv, int profundidade) {

        if (profundidade > 500) {
            return false;
        }

        if (estado.equals("012345678")) {
            return true;
        }

        if (visitados.contains(estado)) {
            return false;
        }
        visitados.add(estado);

        int[] vL = {-1, 0, 1, 0};
        int[] vC = {0, 1, 0, -1};

        for (int i = 0; i < 4; i++) {

            int nL = lv + vL[i];
            int nC = cv + vC[i];

            if (nL >= 0 && nL < TAMANHO && nC >= 0 && nC < TAMANHO) {

                String proximo = trocar(estado, lv, cv, nL, nC);

                if (executarBacktracking(proximo, nL, nC, profundidade + 1)) {

                    rotaSolucao.add(0, new int[]{nL, nC});
                    return true;

                }
            }
        }

        return false;
    }

    private void iniciarBacktracking() {

        rotaSolucao.clear();
        visitados.clear();

        String inicial = lerEstadoAtual();

        int lv = -1;
        int cv = -1;

        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                if (grade[i][j] == null) {
                    lv = i;
                    cv = j;
                }
            }
        }

        if (executarBacktracking(inicial, lv, cv, 0)) {

            passoAtual = 0;
            movimentosExecutados = 0;
            movimentosTotais = rotaSolucao.size();
            resolvendo = true;

        }
    }

    private void realizarMovimentoVazio(int nL, int nC) {

        int lv = -1, cv = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (grade[i][j] == null) {
                    lv = i;
                    cv = j;
                }
            }
        }

        grade[lv][cv] = grade[nL][nC];
        grade[nL][nC] = null;

        recalcularPosicoes();
        venceu = verificarVitoria();
    }

    public static void main(String[] args) {

        new Main();
    }
}

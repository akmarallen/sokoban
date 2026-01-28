
import javax.swing.*;
import java.awt.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.io.IOException;
class Canvas extends JPanel {
    int indexI;
    int indexJ;
    int[][] desk;
    int level = 1;
    int count;

    Image Player;
    Image Box;
    Image Wall;
    Image Over;

    boolean gameOver = false;  // оюндун аяктоосун корсотуу учун флаг

    Canvas() {
        loadImages();
        setBackground(Color.lightGray);
        loadLevel(level);
    }

    public void loadLevel(int level){
        if (level==1) {
            desk = new int[][]{
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
                    {2, 0, 0, 0, 0, 0, 0, 0, 0, 2},
                    {2, 0, 0, 0, 2, 5, 0, 0, 0, 2},
                    {2, 0, 0, 0, 0, 0, 0, 0, 0, 2},
                    {2, 0, 0, 0, 2, 0, 0, 0, 0, 2},
                    {2, 0, 0, 0, 0, 0, 2, 0, 4, 2},
                    {2, 0, 0, 0, 0, 0, 0, 0, 0, 2},
                    {2, 0, 0, 0, 0, 0, 0, 0, 0, 2},
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
            };
            indexI = 2;
            indexJ = 2;
            desk[indexI][indexJ] = 1;
            count = 1;
        }else{
            loadLevelFromFile(level);
        }
        repaint();
    }
    public void loadLevelFromFile(int level) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("levels/level" + level + ".ume"));
            desk = new int[lines.size()][lines.get(0).split(" ").length];
            count = 0;

            for (int i = 0; i < lines.size(); i++) {
                String[] tokens = lines.get(i).split(" ");
                for (int j = 0; j < tokens.length; j++) {
                    desk[i][j] = Integer.parseInt(tokens[j]);

                    // старттык позицияны табуу
                    if (desk[i][j] == 1) {
                        indexI = i;
                        indexJ = j;
                    }
                    // канча коробка бар санын билуу
                    if (desk[i][j] == 5) {
                        count++;

                    }
                }
            }
            repaint();
        } catch (IOException e) {
            System.out.println( e.getMessage()+"-денгээлде ката " );
            endGame();  // Эгерде кийинки денгээл табылбаса оюнду аяктоо
        }
    }

    public void paint(Graphics g) {
        super.paint(g);

        int a = 20;
        int b = 20;

        for (int i = 0; i < desk.length; i++) {
            a = 20;
            for (int j = 0; j < desk[i].length; j++) {

                if (desk[i][j] == 0) {
                    g.setColor(Color.white);
                    g.fillRect(a, b, 50, 50);
                }
                if (desk[i][j] == 1) {
                    g.fillRect(a, b, 50, 50);
                    g.drawImage(Player, a, b, 50, 50, null);
                }
                if (desk[i][j] == 2) {
                    g.setColor(Color.red);
                    g.fillRect(a, b, 50, 50);
                    g.drawImage(Wall, a, b, 50, 50, null);
                }
                if (desk[i][j] == 5) {
                    g.fillRect(a, b, 50, 50);
                    g.drawImage(Box, a, b, 50, 50, null);
                }
                if (desk[i][j] == 4) {
                    g.setColor(Color.green);
                    g.fillRect(a, b, 50, 50);
                    g.drawImage(Over, a, b, 50, 50, null);
                }

                // Если коробка находится на ячейке 4 (код 9), рисуем её поверх ячейки 4
                if (desk[i][j] == 9) {
                    g.setColor(Color.green);  // Фон - целевая ячейка (4)
                    g.fillRect(a, b, 50, 50);
                    g.drawImage(Over, a, b, 50, 50, null);  // Рисуем ячейку "4"
                    g.drawImage(Box, a, b, 50, 50, null);  // Рисуем коробку поверх ячейки 4
                }
                a = a + 53;
            }
            b = b + 53;
        }
        print();
    }


    public void move(String direction) {
        if (gameOver) return;  // Если игра окончена, не двигаться

        switch (direction) {
            case "right":
                moveRight();
                break;
            case "left":
                moveLeft();
                break;
            case "up":
                moveUp();
                break;
            case "down":
                moveDown();
                break;
        }
        repaint();
    }

    public void moveRight() {
        if (canMove(indexI, indexJ + 1)) {
            if (desk[indexI][indexJ + 1] == 5 && desk[indexI][indexJ + 2] == 0) {
                // Передвигаем коробку вправо, если за коробкой пустое место
                desk[indexI][indexJ + 2] = 5;
                desk[indexI][indexJ + 1] = 1;
                desk[indexI][indexJ] = 0;
                indexJ++;
            } else if (desk[indexI][indexJ + 1] == 5 && desk[indexI][indexJ + 2] == 4) {
                // Коробка попала на ячейку 4
                desk[indexI][indexJ] = 0;
                desk[indexI][indexJ + 1] = 1;
                desk[indexI][indexJ + 2] = 9;  // 9 - коробка на целевой ячейке (перекрыта)
                indexJ++;
                count--;
                if(count==0){
                    level++;
                    loadLevel(level);
                }
            } else if (desk[indexI][indexJ + 1] == 0) {
                desk[indexI][indexJ] = 0;
                indexJ++;
                desk[indexI][indexJ] = 1;
            }
        }
    }

    public void moveLeft() {
        if (canMove(indexI, indexJ - 1)) {
            if (desk[indexI][indexJ - 1] == 5 && desk[indexI][indexJ - 2] == 0) {
                desk[indexI][indexJ - 2] = 5;
                desk[indexI][indexJ - 1] = 1;
                desk[indexI][indexJ] = 0;
                indexJ--;
            } else if (desk[indexI][indexJ - 1] == 5 && desk[indexI][indexJ - 2] == 4) {
                desk[indexI][indexJ] = 0;
                desk[indexI][indexJ - 1] = 1;
                desk[indexI][indexJ - 2] = 9;  // Коробка на целевой ячейке
                indexJ--;
                count--;
                if (count == 0) {
                    level++;
                    loadLevel(level);
                }

            } else if (desk[indexI][indexJ - 1] == 0) {
                desk[indexI][indexJ] = 0;
                indexJ--;
                desk[indexI][indexJ] = 1;
            }
        }
    }


    public void moveUp() {
        if (canMove(indexI - 1, indexJ)) {
            if (desk[indexI - 1][indexJ] == 5 && desk[indexI - 2][indexJ] == 0) {
                desk[indexI - 2][indexJ] = 5;
                desk[indexI - 1][indexJ] = 1;
                desk[indexI][indexJ] = 0;
                indexI--;
            } else if (desk[indexI - 1][indexJ] == 5 && desk[indexI - 2][indexJ] == 4) {
                desk[indexI][indexJ] = 0;
                desk[indexI - 1][indexJ] = 1;
                desk[indexI - 2][indexJ] = 9;  // Коробка на целевой ячейке
                indexI--;
                count--;
                if (count == 0) {
                    level++;
                    loadLevel(level);
                }
            } else if (desk[indexI - 1][indexJ] == 0) {
                desk[indexI][indexJ] = 0;
                indexI--;
                desk[indexI][indexJ] = 1;
            }
        }
    }


    public void moveDown() {
        if (canMove(indexI + 1, indexJ)) {
            if (desk[indexI + 1][indexJ] == 5 && desk[indexI + 2][indexJ] == 0) {
                desk[indexI + 2][indexJ] = 5;
                desk[indexI + 1][indexJ] = 1;
                desk[indexI][indexJ] = 0;
                indexI++;
            } else if (desk[indexI + 1][indexJ] == 5 && desk[indexI + 2][indexJ] == 4) {
                desk[indexI][indexJ] = 0;
                desk[indexI + 1][indexJ] = 1;
                desk[indexI + 2][indexJ] = 9;  // Коробка на целевой ячейке
                indexI++;
                count--;
                if (count == 0) {
                    level++;
                    loadLevel(level);
                }
            } else if (desk[indexI + 1][indexJ] == 0) {
                desk[indexI][indexJ] = 0;
                indexI++;
                desk[indexI][indexJ] = 1;
            }
        }
    }


    public boolean canMove(int i, int j) {
        return !(desk[i][j] == 2 || (desk[i][j] == 3 && desk[i + (i - indexI)][j + (j - indexJ)] == 2));
    }

    public void endGame() {
        gameOver = true;
        JOptionPane.showMessageDialog(this, "Оюн аяктады!");
        System.exit(0);  // Программа аяктады
    }

    public void loadImages() {
        try {
            Player = ImageIO.read(new File("image/pirate.png"));
            Box = ImageIO.read(new File("image/box.png"));
            Wall = ImageIO.read(new File("image/unnamed.png"));
            Over = ImageIO.read(new File("image/mark.png"));
        } catch (IOException e) {
            System.out.println("Error loading images: " + e.getMessage());
            endGame();
        }
    }


    public void print() {
        System.out.println();
        for (int[] row : desk) {
            for (int cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }
    }
}

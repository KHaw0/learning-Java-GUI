import javax.swing.*;

public class Main {
    public static void main(String[] args){
        JFrame fr = new JFrame();
        fr.setTitle("LearningJavaGUI");
        fr.setSize(600, 400);
        fr.setResizable(false);

        JButton jb = new JButton("Button1");
        fr.add(jb);

        fr.setLocationRelativeTo(null);
        fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fr.setVisible(true);
    }
}
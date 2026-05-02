import javax.swing.*;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        try {
            System.setProperty("file.encoding", "UTF-8");
            System.setProperty("sun.jnu.encoding", "UTF-8");
            
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8.name()));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8.name()));
            
            Locale.setDefault(Locale.CHINA);
            
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            UIManager.put("OptionPane.messageFont", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 13));
            UIManager.put("OptionPane.buttonFont", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 12));
            UIManager.put("Label.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 12));
            UIManager.put("Button.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 12));
            UIManager.put("TextField.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 12));
            UIManager.put("TextArea.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 12));
            UIManager.put("ComboBox.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 12));
            UIManager.put("TitledBorder.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.BOLD, 12));
            
        } catch (Exception e) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ex) {
                System.err.println("无法设置外观样式，使用默认样式: " + ex.getMessage());
            }
        }

        SwingUtilities.invokeLater(() -> {
            TypingGUI gui = new TypingGUI();
            gui.showGUI();
        });
    }
}

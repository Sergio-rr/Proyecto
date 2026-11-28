import javax.swing.SwingUtilities;
import view.MenuPrincipal;
public class Proyecto{

    public static void main(String[] args){

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MenuPrincipal menu = new MenuPrincipal();// Crea la instancia de la interfaz gráfica
                menu.setVisible(true);//La hace visible
                menu.setLocationRelativeTo(null);//Centra la ventana en la pantalla
            }
        });
    }
}

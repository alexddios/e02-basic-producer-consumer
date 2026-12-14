import model.IModel;
import model.Model;
import presenter.Presenter;
import view.IView;
import view.View;
import view.estilo.Tema;

void main(){
    IModel model = new Model();
    Tema.aplicarTema();
    IView view = new View();
    Presenter presenter = new Presenter(view,model);
    view.setPresenter(presenter);
    view.start();
}
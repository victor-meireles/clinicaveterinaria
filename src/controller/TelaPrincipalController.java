package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class TelaPrincipalController {

	@FXML
	private Button btnPet;

	@FXML
	private Button btnTutor;

	@FXML
	private void onPet() {
		trocaCena("/application/teladepet.fxml", btnPet, "Não foi possível abrir a tela de cadastro de pets!");
	}

	@FXML
	private void onTutor() {
		trocaCena("/application/teladetutor.fxml", btnTutor, "Não foi possível abrir a tela de cadastro de tutores!");
	}

	private void trocaCena(String caminhoFxml, Node origem, String mensagemErro) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(caminhoFxml));
			Parent root = loader.load();

			Stage stage = (Stage) origem.getScene().getWindow();
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
			stage.setScene(scene);
			stage.show();
		} catch (Exception e) {
			mostraAlerta(AlertType.ERROR, "Erro ao abrir tela", mensagemErro + " " + e.getMessage());
		}
	}

	private void mostraAlerta(AlertType tipo, String titulo, String mensagem) {
		Alert alert = new Alert(tipo);
		alert.setTitle(titulo);
		alert.setHeaderText(null);
		alert.setContentText(mensagem);
		alert.showAndWait();
	}
}
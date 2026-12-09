package controller;

import dao.TutorDAO;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Tutor;

public class TutorController {
	private TutorDAO dao = new TutorDAO();
	
	@FXML
	private TextField txtNome;
	@FXML 
	private TextField txtTelefone;
	@FXML
	private TextField txtCPF;
	
	@FXML
	private Button btnSalvar;
	@FXML
	private Button btnExcluir;
	@FXML
	private Button btnCancelar;
	@FXML
	private Button btnVoltar;
	
	@FXML
	private TableView<Tutor> tbTutor;
	@FXML
	private TableColumn<Tutor, String> colNome;
	@FXML
	private TableColumn<Tutor, String> colTelefone;
	@FXML
	private TableColumn<Tutor, String> colCPF;
	
	@FXML
	public void initialize() {
		configuraTabela();
		centralizaColuna(colNome);
		centralizaColuna(colTelefone);
		centralizaColuna(colCPF);
		atualizaDadosTabela();
		configuraBindings();
	}
	
	@FXML
	private void onSalvar() {
		String nome = txtNome.getText().trim();
		String telefone = txtTelefone.getText().trim();
		String cpf = txtCPF.getText().trim().replace(',', '.');

		if (nome.isEmpty() || telefone.isEmpty() || cpf.isEmpty()) {
			mostraAlerta(AlertType.WARNING, "Campos obrigatórios", "Preencha nome, telefone e CPF!");
			return;
		}
		
		try {
			Tutor tutor = tbTutor.getSelectionModel().getSelectedItem();
			if (tutor == null) {
				tutor = new Tutor();
			}
			pegaValores(tutor);
			dao.salvar(tutor);
			atualizaDadosTabela();
			limpaFormulario();
			mostraAlerta(AlertType.INFORMATION, "Sucesso", "Tutor salvo com sucesso!");
			} catch (Exception e) {
				mostraAlerta(AlertType.ERROR, "Erro ao salvar", "Não foi possível salvar um tutor!");
			}			
	}
	
	@FXML
	private void onExcluir() {
	    Tutor selecionado = tbTutor.getSelectionModel().getSelectedItem();

	    if (selecionado == null) {
	        mostraAlerta(AlertType.WARNING, "Nenhum tutor selecionado",
	                "Selecione um tutor para excluir!");
	        return;
	    }

	    try {
	    	dao.excluir(selecionado);
	        atualizaDadosTabela();
	        mostraAlerta(AlertType.INFORMATION, "Sucesso",
	                "Tutor excluído com sucesso!");
	    } catch (Exception e) {
	        mostraAlerta(AlertType.ERROR, "Erro ao excluir",
	                "Não foi possível excluir o tutor: " + e.getMessage());
	    }
	}
	
	@FXML
	private void onCancelar() {
		limpaFormulario();
	}
	
	 @FXML
	    public void onVoltar() {
	    	try {
	    		FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/telaprincipal.fxml"));
	    		Parent root = loader.load();
	    		
	    		Stage stage = (Stage) btnVoltar.getScene().getWindow();
	    		stage.setScene(new Scene(root));
	    		stage.show();
	    	} catch (Exception e) {
	    		mostraAlerta(AlertType.ERROR, "Erro ao voltar", "Não foi possível abrir a tela anterior!: " + e.getMessage());
	    	}
	    }
	 
	private void configuraTabela() {
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
		colCPF.setCellValueFactory(new PropertyValueFactory<>("cpf"));
		}
		
	private void pegaValores(Tutor tutor) {
		tutor.setNome(txtNome.getText().trim());
		tutor.setTelefone(txtTelefone.getText().trim());
		tutor.setCpf(txtCPF.getText().trim().replace(',','.'));
	}
	
	private void atualizaDadosTabela() {
		tbTutor.getItems().setAll(dao.listarTodos());
	}
	
	private void limpaFormulario() {
        txtNome.clear();
        txtTelefone.clear();
        txtCPF.clear();
        tbTutor.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }
	
	private void configuraBindings() {
		BooleanBinding camposVazios = txtNome.textProperty().isEmpty()
                .or(txtTelefone.textProperty().isEmpty())
                .or(txtCPF.textProperty().isEmpty());

        BooleanBinding nadaSelecionado = tbTutor.getSelectionModel().selectedItemProperty().isNull();

        btnExcluir.disableProperty().bind(nadaSelecionado);
        btnCancelar.disableProperty().bind(nadaSelecionado.and(camposVazios));
        btnSalvar.disableProperty().bind(camposVazios);

        tbTutor.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtTelefone.setText(novo.getTelefone());
                txtCPF.setText(novo.getCpf());
            }
        });
	}
	
	private <Celula> void centralizaColuna(TableColumn<Tutor, Celula> coluna) {
	    coluna.setCellFactory(col -> new TableCell<Tutor, Celula>() {
	        @Override
	        protected void updateItem(Celula item, boolean empty) {
	            super.updateItem(item, empty);
	            setAlignment(Pos.CENTER);
	            if (empty || item == null) {
	                setText(null);
	            } else {
	                setText(item.toString());
	            }
	        }
	    });
	}
	
	private void mostraAlerta(AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}

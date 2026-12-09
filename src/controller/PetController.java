package controller;

import java.time.LocalDate;

import dao.PetDAO;
import dao.TutorDAO;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.Pet;
import model.Tutor;

public class PetController {
	private PetDAO petDao = new PetDAO();
	private TutorDAO tutorDao = new TutorDAO();

	@FXML
	private TextField txtNome;
	@FXML
	private TextField txtPeso;
	@FXML
	private TextField txtPesquisar;
	@FXML
	private ComboBox<String> cbEspecie;
	@FXML
	private ComboBox<Tutor> cbTutor;
	@FXML
	private DatePicker dpDataNascimento;

	@FXML
	private Button btnSalvar;
	@FXML
	private Button btnExcluir;
	@FXML
	private Button btnCancelar;
	@FXML
	private Button btnVoltar;
	@FXML
	private Button btnPesquisar;

	@FXML
	private TableView<Pet> tbPet;
	@FXML
	private TableColumn<Pet, String> colNome;
	@FXML
	private TableColumn<Pet, String> colEspecie;
	@FXML
	private TableColumn<Pet, Double> colPeso;
	@FXML
	private TableColumn<Pet, LocalDate> colDataNascimento;
	@FXML
	private TableColumn<Pet, String> colTutor;

	@FXML
	public void initialize() {
		cbEspecie.getItems().addAll("Cachorro", "Gato", "Ave", "Roedor");
		configuraTabela();
		centralizaColuna(colNome);
		centralizaColuna(colPeso);
		centralizaColuna(colEspecie);
		centralizaColuna(colTutor);
		centralizaColuna(colDataNascimento);
		configuraComboTutor();
		atualizaDadosTabela();
		configuraBindings();
	}

	@FXML
	private void onSalvar() {
		String nome = txtNome.getText().trim();
		String pesoTexto = txtPeso.getText().trim().replace(",", ".");
		String especie = cbEspecie.getValue();
		Tutor tutorSelecionado = cbTutor.getValue();
		LocalDate data = dpDataNascimento.getValue();

		if (nome.isEmpty() || pesoTexto.isEmpty() || especie == null || tutorSelecionado == null || data == null) {
			mostraAlerta(AlertType.WARNING, "Campos obrigatórios",
					"Preencha nome, peso, espécie, tutor e data!");
			return;
		}

		try {
			double peso = Double.parseDouble(pesoTexto);

			Pet pet = tbPet.getSelectionModel().getSelectedItem();
			if (pet == null) {
				pet = new Pet();
			}

			pegaValores(pet, peso, tutorSelecionado);
			petDao.salvar(pet);
			atualizaDadosTabela();
			limpaFormulario();
			mostraAlerta(AlertType.INFORMATION, "Sucesso", "Pet salvo com sucesso!");
		} catch (NumberFormatException e) {
			mostraAlerta(AlertType.WARNING, "Peso inválido", "Informe um número válido para o peso!");
		} catch (Exception e) {
			mostraAlerta(AlertType.ERROR, "Erro ao salvar",
					"Não foi possível salvar o pet: " + e.getMessage());
		}
	}

	@FXML
	private void onExcluir() {
		Pet selecionado = tbPet.getSelectionModel().getSelectedItem();

		if (selecionado == null) {
			mostraAlerta(AlertType.WARNING, "Nenhum pet selecionado",
					"Selecione um pet para excluir!");
			return;
		}

		try {
			petDao.excluir(selecionado.getId());
			atualizaDadosTabela();
			limpaFormulario();
			mostraAlerta(AlertType.INFORMATION, "Sucesso",
					"Pet excluído com sucesso!");
		} catch (Exception e) {
			mostraAlerta(AlertType.ERROR, "Erro ao excluir",
					"Não foi possível excluir o pet: " + e.getMessage());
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
			mostraAlerta(AlertType.ERROR, "Erro ao voltar",
					"Não foi possível abrir a tela anterior!: " + e.getMessage());
		}
	}
	
	@FXML
	void onPesquisar() {
		tbPet.setItems(FXCollections.observableArrayList(
				petDao.pesquisaPorNome(txtPesquisar.getText().trim())));
	}

	private void configuraTabela() {
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
		colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));
		colDataNascimento.setCellValueFactory(new PropertyValueFactory<>("data"));
		colTutor.setCellValueFactory(cellData -> {
		    Tutor tutor = cellData.getValue().getDono();

		    if (tutor != null) {
		        return new SimpleStringProperty(tutor.getNome());
		    }

		    return new SimpleStringProperty("");
		});
	}

	private void configuraComboTutor() {
		cbTutor.getItems().setAll(tutorDao.listarTodos());
		cbTutor.setConverter(new StringConverter<Tutor>() {
			@Override
			public String toString(Tutor tutor) {
				if (tutor == null) {
					return "";
				}
				return tutor.getNome();
			}

			@Override
			public Tutor fromString(String string) {
				return null;
			}
		});
	}

	private void pegaValores(Pet pet, double peso, Tutor tutorSelecionado) {
		pet.setNome(txtNome.getText().trim());
		pet.setEspecie(cbEspecie.getValue());
		pet.setPeso(peso);
		pet.setDono(tutorSelecionado);
		pet.setData(dpDataNascimento.getValue());
	}

	private void atualizaDadosTabela() {
		tbPet.getItems().setAll(petDao.listarTodos());
	}

	private void limpaFormulario() {
		txtNome.clear();
		txtPeso.clear();
		cbEspecie.setValue(null);
		cbTutor.setValue(null);
		dpDataNascimento.setValue(null);
		tbPet.getSelectionModel().clearSelection();
		txtNome.requestFocus();
	}

	private void configuraBindings() {
		BooleanBinding camposVazios = txtNome.textProperty().isEmpty()
				.or(txtPeso.textProperty().isEmpty())
				.or(cbEspecie.valueProperty().isNull())
				.or(cbTutor.valueProperty().isNull())
				.or(dpDataNascimento.valueProperty().isNull());

		BooleanBinding nadaSelecionado = tbPet.getSelectionModel().selectedItemProperty().isNull();

		btnExcluir.disableProperty().bind(nadaSelecionado);
		btnCancelar.disableProperty().bind(nadaSelecionado.and(camposVazios));
		btnSalvar.disableProperty().bind(camposVazios);

		tbPet.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
			if (novo != null) {
				txtNome.setText(novo.getNome());
				txtPeso.setText(String.valueOf(novo.getPeso()));
				cbEspecie.setValue(novo.getEspecie());
				cbTutor.setValue(novo.getDono());
				dpDataNascimento.setValue(novo.getData());
			}
		});
	}
	
	private <Celula> void centralizaColuna(TableColumn<Pet, Celula> pet) {
	    pet.setCellFactory(col -> new TableCell<Pet, Celula>() {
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
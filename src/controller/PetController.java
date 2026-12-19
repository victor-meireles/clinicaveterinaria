package controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.Set;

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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.Pet;
import model.Tutor;

public class PetController {
	private static final Set<String> CONECTIVOS = Set.of("da", "de", "do", "das", "dos");
	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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
		formataColunaData(colDataNascimento);
		configuraMascaraNome();
		configuraComboTutor();
		configuraDatePicker();
		bloqueiaDatasFuturas();
		atualizaDadosTabela();
		configuraBindings();
	}

	@FXML
	private void onSalvar() {
		String nome = formataNome(txtNome.getText());
		String pesoTexto = txtPeso.getText().trim().replace(",", ".");
		String especie = cbEspecie.getValue();
		Tutor tutorSelecionado = cbTutor.getValue();
		String textoData = dpDataNascimento.getEditor().getText().trim();
		LocalDate data = dpDataNascimento.getValue();

		if (nome.isEmpty() || pesoTexto.isEmpty() || especie == null || tutorSelecionado == null
				|| (data == null && textoData.isEmpty())) {
			mostraAlerta(AlertType.WARNING, "Campos obrigatórios",
					"Preencha nome, peso, espécie, tutor e data!");
			return;
		}

		if (data == null) {
			mostraAlerta(AlertType.WARNING, "Data inválida",
					"Informe uma data válida no formato dd/MM/aaaa!");
			return;
		}

		try {
			double peso = Double.parseDouble(pesoTexto);

			Pet pet = tbPet.getSelectionModel().getSelectedItem();
			if (pet == null) {
				pet = new Pet();
			}

			pegaValores(pet, nome, peso, tutorSelecionado, data);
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

		Alert confirmacao = new Alert(AlertType.CONFIRMATION);
		confirmacao.setTitle("Confirmar exclusão");
		confirmacao.setHeaderText("Excluir pet");
		confirmacao.setContentText("Deseja realmente excluir o pet \"" + selecionado.getNome() + "\"?");

		Optional<ButtonType> resposta = confirmacao.showAndWait();
		if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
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
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/telaprincipal.fxml"));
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

	private void pegaValores(Pet pet, String nomeFormatado, double peso, Tutor tutorSelecionado, LocalDate data) {
		pet.setNome(nomeFormatado);
		pet.setEspecie(cbEspecie.getValue());
		pet.setPeso(peso);
		pet.setDono(tutorSelecionado);
		pet.setData(data);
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
		dpDataNascimento.getEditor().clear();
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

	private void configuraMascaraNome() {
		txtNome.setTextFormatter(new TextFormatter<>(change -> {
			if (!change.isContentChange()) {
				return change;
			}

			String textoNovo = change.getControlNewText();
			if (!textoNovo.matches("[\\p{L}\\s'-]*")) {
				return null;
			}

			String inserido = change.getText();
			if (!inserido.isEmpty()) {
				int inicio = change.getRangeStart();
				String textoAtual = change.getControlText();

				boolean inicioDePalavra = (inicio == 0)
						|| Character.isWhitespace(textoAtual.charAt(inicio - 1))
						|| textoAtual.charAt(inicio - 1) == '-';

				if (inicioDePalavra) {
					boolean jaTevePalavraAntes = textoAtual.substring(0, inicio).trim().length() > 0;
					String palavraSeguinte = extraiPalavraSeguinte(textoAtual, change.getRangeEnd());
					String palavraCompleta = (inserido + palavraSeguinte).trim().toLowerCase();

					boolean evitarMaiuscula = jaTevePalavraAntes
							&& textoAtual.charAt(inicio - 1) != '-'
							&& CONECTIVOS.contains(palavraCompleta);

					for (int i = 0; i < inserido.length(); i++) {
						char c = inserido.charAt(i);
						if (Character.isLetter(c)) {
							char letraAjustada = evitarMaiuscula
									? Character.toLowerCase(c)
									: Character.toUpperCase(c);
							String ajustado = inserido.substring(0, i)
									+ letraAjustada
									+ inserido.substring(i + 1);
							change.setText(ajustado);
							break;
						}
					}
				}
			}

			return change;
		}));
	}

	private String extraiPalavraSeguinte(String texto, int indiceInicial) {
		StringBuilder sb = new StringBuilder();
		for (int i = indiceInicial; i < texto.length(); i++) {
			char c = texto.charAt(i);
			if (Character.isLetter(c) || c == '\'') {
				sb.append(c);
			} else {
				break;
			}
		}
		return sb.toString();
	}

	private String formataNome(String texto) {
		if (texto == null) {
			return "";
		}

		String limpo = texto.trim().replaceAll("\\s+", " ");
		if (limpo.isEmpty()) {
			return "";
		}

		String[] palavras = limpo.toLowerCase().split(" ");
		StringBuilder resultado = new StringBuilder();

		for (int i = 0; i < palavras.length; i++) {
			String palavra = palavras[i];
			boolean eConectivo = i > 0 && CONECTIVOS.contains(palavra);

			if (eConectivo) {
				resultado.append(palavra);
			} else {
				resultado.append(Character.toUpperCase(palavra.charAt(0)))
						.append(palavra.substring(1));
			}

			if (i < palavras.length - 1) {
				resultado.append(" ");
			}
		}

		return resultado.toString();
	}

	private <Celula> void centralizaColuna(TableColumn<Pet, Celula> coluna) {
		coluna.setCellFactory(col -> new TableCell<Pet, Celula>() {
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

	private void formataColunaData(TableColumn<Pet, LocalDate> coluna) {
		coluna.setCellFactory(col -> new TableCell<Pet, LocalDate>() {
			@Override
			protected void updateItem(LocalDate item, boolean empty) {
				super.updateItem(item, empty);
				setAlignment(Pos.CENTER);
				if (empty || item == null) {
					setText(null);
				} else {
					setText(FORMATO_DATA.format(item));
				}
			}
		});
	}

	private void configuraDatePicker() {
		dpDataNascimento.setPromptText("dd/MM/aaaa");

		dpDataNascimento.setConverter(new StringConverter<LocalDate>() {
			@Override
			public String toString(LocalDate data) {
				if (data == null) {
					return "";
				}
				return FORMATO_DATA.format(data);
			}

			@Override
			public LocalDate fromString(String texto) {
				if (texto == null || texto.trim().isEmpty()) {
					return null;
				}
				try {
					return LocalDate.parse(texto.trim(), FORMATO_DATA);
				} catch (DateTimeParseException e) {
					return null;
				}
			}
		});
	}

	private void bloqueiaDatasFuturas() {
		dpDataNascimento.setDayCellFactory(picker -> new DateCell() {
			@Override
			public void updateItem(LocalDate data, boolean empty) {
				super.updateItem(data, empty);
				if (!empty && data != null && data.isAfter(LocalDate.now())) {
					setDisable(true);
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
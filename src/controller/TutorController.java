package controller;

import java.util.Optional;
import java.util.Set;

import dao.TutorDAO;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Tutor;

public class TutorController {
	private static final Set<String> CONECTIVOS = Set.of("da", "de", "do", "das", "dos");

	private TutorDAO dao = new TutorDAO();

	private boolean formatandoTelefone = false;
	private boolean formatandoCPF = false;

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
		configuraMascaraNome();
		configuraMascaras();
		atualizaDadosTabela();
		configuraBindings();
	}

	@FXML
	private void onSalvar() {
		String nome = formataNome(txtNome.getText());
		String telefone = txtTelefone.getText().trim();
		String cpf = txtCPF.getText().trim();

		if (nome.isEmpty() || telefone.isEmpty() || cpf.isEmpty()) {
			mostraAlerta(AlertType.WARNING, "Campos obrigatórios", "Preencha nome, telefone e CPF!");
			return;
		}

		if (somenteDigitos(telefone).length() != 11) {
			mostraAlerta(AlertType.WARNING, "Telefone inválido",
					"Informe o telefone completo no formato (XX) XXXXX-XXXX!");
			return;
		}

		if (somenteDigitos(cpf).length() != 11) {
			mostraAlerta(AlertType.WARNING, "CPF inválido",
					"Informe o CPF completo no formato XXX.XXX.XXX-XX!");
			return;
		}

		try {
			Tutor tutor = tbTutor.getSelectionModel().getSelectedItem();
			if (tutor == null) {
				tutor = new Tutor();
			}
			pegaValores(tutor, nome);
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

		Alert confirmacao = new Alert(AlertType.CONFIRMATION);
		confirmacao.setTitle("Confirmar exclusão");
		confirmacao.setHeaderText("Excluir tutor");
		confirmacao.setContentText("Deseja realmente excluir o tutor \"" + selecionado.getNome() + "\"?");

		Optional<ButtonType> resposta = confirmacao.showAndWait();
		if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
			return;
		}

		try {
			dao.excluir(selecionado);
			atualizaDadosTabela();
			limpaFormulario();
			mostraAlerta(AlertType.INFORMATION, "Sucesso",
					"Tutor excluído com sucesso!");
		} catch (Exception e) {
			if (isViolacaoChaveEstrangeira(e)) {
				mostraAlerta(AlertType.WARNING, "Exclusão não permitida",
						"Não é possível excluir este tutor porque existem pets vinculados a ele.");
			} else {
				mostraAlerta(AlertType.ERROR, "Erro ao excluir",
						"Não foi possível excluir o tutor: " + e.getMessage());
			}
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

	private void configuraTabela() {
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
		colCPF.setCellValueFactory(new PropertyValueFactory<>("cpf"));
	}

	private void pegaValores(Tutor tutor, String nomeFormatado) {
		tutor.setNome(nomeFormatado);
		tutor.setTelefone(txtTelefone.getText().trim());
		tutor.setCpf(txtCPF.getText().trim());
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

	private void configuraMascaras() {
		txtTelefone.setTextFormatter(new TextFormatter<>(change -> {
			if (!change.isContentChange()) {
				return change;
			}
			String textoNovo = change.getControlNewText();
			if (!textoNovo.matches("[0-9()\\s-]*")) {
				return null;
			}
			if (somenteDigitos(textoNovo).length() > 11) {
				return null;
			}
			return change;
		}));

		txtCPF.setTextFormatter(new TextFormatter<>(change -> {
			if (!change.isContentChange()) {
				return change;
			}
			String textoNovo = change.getControlNewText();
			if (!textoNovo.matches("[0-9.-]*")) {
				return null;
			}
			if (somenteDigitos(textoNovo).length() > 11) {
				return null;
			}
			return change;
		}));

		txtTelefone.textProperty().addListener((obs, antigo, novo) -> {
			if (formatandoTelefone || novo == null) {
				return;
			}
			String formatado = formataTelefone(somenteDigitos(novo));
			if (!formatado.equals(novo)) {
				formatandoTelefone = true;
				Platform.runLater(() -> {
					try {
						txtTelefone.setText(formatado);
						txtTelefone.positionCaret(formatado.length());
					} finally {
						formatandoTelefone = false;
					}
				});
			}
		});

		txtCPF.textProperty().addListener((obs, antigo, novo) -> {
			if (formatandoCPF || novo == null) {
				return;
			}
			String formatado = formataCpf(somenteDigitos(novo));
			if (!formatado.equals(novo)) {
				formatandoCPF = true;
				Platform.runLater(() -> {
					try {
						txtCPF.setText(formatado);
						txtCPF.positionCaret(formatado.length());
					} finally {
						formatandoCPF = false;
					}
				});
			}
		});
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

	private String somenteDigitos(String texto) {
		if (texto == null) {
			return "";
		}
		return texto.replaceAll("\\D", "");
	}

	private String formataTelefone(String digitos) {
		if (digitos.isEmpty()) {
			return "";
		} else if (digitos.length() <= 2) {
			return "(" + digitos;
		} else if (digitos.length() <= 7) {
			return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2);
		} else {
			return "(" + digitos.substring(0, 2) + ") "
					+ digitos.substring(2, 7) + "-" + digitos.substring(7);
		}
	}

	private String formataCpf(String digitos) {
		if (digitos.isEmpty()) {
			return "";
		} else if (digitos.length() <= 3) {
			return digitos;
		} else if (digitos.length() <= 6) {
			return digitos.substring(0, 3) + "." + digitos.substring(3);
		} else if (digitos.length() <= 9) {
			return digitos.substring(0, 3) + "."
					+ digitos.substring(3, 6) + "." + digitos.substring(6);
		} else {
			return digitos.substring(0, 3) + "."
					+ digitos.substring(3, 6) + "."
					+ digitos.substring(6, 9) + "-" + digitos.substring(9);
		}
	}

	private boolean isViolacaoChaveEstrangeira(Throwable erro) {
		Throwable atual = erro;
		while (atual != null) {
			String mensagem = atual.getMessage();
			if (mensagem != null && (mensagem.contains("1451")
					|| mensagem.contains("23000")
					|| mensagem.toLowerCase().contains("foreign key"))) {
				return true;
			}
			atual = atual.getCause();
		}
		return false;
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
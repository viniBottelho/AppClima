package com.example.appclima;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int CODIGO_PERMISSAO_LOCALIZACAO = 200;

    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    private TextView txtLatitude, txtLongitude, txtEndereco;
    private TextView txtTemperatura, txtSensacao, txtCondicao, txtVento, txtDataHora;
    private TextView txtStatus, txtListaVazia;
    private EditText edtObservacao;
    private CheckBox chkFavorita, chkSomenteFavoritas;
    private Button btnObterClima, btnSalvar;
    private RecyclerView recyclerConsultas;

    private List<Consulta> listaConsultas = new ArrayList<>();
    private List<Consulta> listaFiltrada = new ArrayList<>();

    private ConsultaAdapter adapter;

    // Consulta recém-obtida da API, ainda não salva
    private Consulta consultaAtual = null;

    // Consulta da lista que está sendo editada
    private Consulta consultaEditando = null;

    private String enderecoAtual = "";
    private boolean operacaoEmAndamento = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    Insets teclado = insets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            Math.max(systemBars.bottom, teclado.bottom)
                    );

                    return insets;
                }
        );

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);
        txtEndereco = findViewById(R.id.txtEndereco);
        txtTemperatura = findViewById(R.id.txtTemperatura);
        txtSensacao = findViewById(R.id.txtSensacao);
        txtCondicao = findViewById(R.id.txtCondicao);
        txtVento = findViewById(R.id.txtVento);
        txtDataHora = findViewById(R.id.txtDataHora);
        txtStatus = findViewById(R.id.txtStatus);
        txtListaVazia = findViewById(R.id.txtListaVazia);

        edtObservacao = findViewById(R.id.edtObservacao);
        chkFavorita = findViewById(R.id.chkFavorita);
        chkSomenteFavoritas = findViewById(R.id.chkSomenteFavoritas);

        btnObterClima = findViewById(R.id.btnObterClima);
        btnSalvar = findViewById(R.id.btnSalvar);
        recyclerConsultas = findViewById(R.id.recyclerConsultas);

        recyclerConsultas.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ConsultaAdapter(listaFiltrada);
        recyclerConsultas.setAdapter(adapter);

        adapter.setOnItemClickListener(consulta -> editarConsulta(consulta));
        adapter.setOnItemLongClickListener(consulta -> confirmarExclusao(consulta));

        btnObterClima.setOnClickListener(v -> verificarPermissao());
        btnSalvar.setOnClickListener(v -> salvarConsulta());

        chkSomenteFavoritas.setOnCheckedChangeListener(
                (buttonView, isChecked) -> filtrarConsultas()
        );

        carregarConsultas();
    }

    private boolean temPermissaoLocalizacao() {
        return ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void verificarPermissao() {
        if (operacaoEmAndamento) {
            return;
        }

        if (temPermissaoLocalizacao()) {
            obterLocalizacao();
        } else {
            // No Android 12+ as duas permissões precisam ser pedidas juntas
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    CODIGO_PERMISSAO_LOCALIZACAO
            );
        }
    }

    // Resposta do usuário à janela de permissão
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CODIGO_PERMISSAO_LOCALIZACAO) {
            if (temPermissaoLocalizacao()) {
                obterLocalizacao();
            } else {
                permissaoNegada();
            }
        }
    }

    private void permissaoNegada() {
        txtStatus.setText("Permissão de localização negada. Sem ela o app não consegue "
                + "descobrir onde você está nem buscar o clima.");

        new AlertDialog.Builder(this)
                .setTitle("Permissão necessária")
                .setMessage("O app usa o GPS para obter a latitude e a longitude e "
                        + "enviar para a API de clima. Toque novamente em "
                        + "\"Obter localização e clima\" e permita o acesso. Se a janela "
                        + "não aparecer mais, libere a localização nas configurações do app.")
                .setPositiveButton("Entendi", null)
                .show();
    }

    private void obterLocalizacao() {
        if (!temPermissaoLocalizacao()) {
            permissaoNegada();
            return;
        }

        limparCampos();

        operacaoEmAndamento = true;
        btnObterClima.setEnabled(false);
        txtStatus.setText("Obtendo localização pelo GPS...");

        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            double latitude = location.getLatitude();
                            double longitude = location.getLongitude();

                            txtLatitude.setText(String.format(Locale.getDefault(),
                                    "Latitude: %.5f", latitude));
                            txtLongitude.setText(String.format(Locale.getDefault(),
                                    "Longitude: %.5f", longitude));

                            obterEndereco(latitude, longitude);
                            consultarClima(latitude, longitude);
                        } else {
                            finalizarErro("Não foi possível obter a localização. Verifique se "
                                    + "o GPS está ligado (abra o Google Maps uma vez) e tente "
                                    + "novamente.");
                        }
                    })
                    .addOnFailureListener(e ->
                            finalizarErro("Erro ao obter a localização: " + e.getMessage())
                    );
        } catch (SecurityException e) {
            finalizarErro("Permissão de localização negada.");
        }
    }

    private void obterEndereco(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && !addresses.isEmpty()) {
                enderecoAtual = addresses.get(0).getAddressLine(0);
            } else {
                enderecoAtual = "Endereço não encontrado";
            }
        } catch (Exception e) {
            Log.e("GPS", "Erro ao obter endereço", e);
            enderecoAtual = "Endereço não encontrado";
        }

        txtEndereco.setText("Local aproximado: " + enderecoAtual);
    }

//consulta API
    private void consultarClima(double latitude, double longitude) {
        txtStatus.setText("Consultando a API de clima...");

        new Thread(() -> {
            try {
                URL url = new URL("https://api.open-meteo.com/v1/forecast"
                        + "?latitude=" + latitude
                        + "&longitude=" + longitude
                        + "&current=temperature_2m,apparent_temperature,"
                        + "weather_code,wind_speed_10m"
                        + "&timezone=auto");

                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestMethod("GET");
                conexao.setConnectTimeout(10000);
                conexao.setReadTimeout(10000);

                int codigoResposta = conexao.getResponseCode();

                if (codigoResposta != 200) {
                    runOnUiThread(() -> finalizarErro(
                            "A API de clima está indisponível (código "
                                    + codigoResposta + "). Tente novamente."));
                    return;
                }

                BufferedReader leitor = new BufferedReader(
                        new InputStreamReader(conexao.getInputStream())
                );

                StringBuilder json = new StringBuilder();
                String linha;

                while ((linha = leitor.readLine()) != null) {
                    json.append(linha);
                }

                leitor.close();
                conexao.disconnect();

                Log.d("JSON", json.toString());

                Gson gson = new Gson();
                RespostaClima resposta = gson.fromJson(json.toString(), RespostaClima.class);

                runOnUiThread(() -> {
                    if (resposta == null || resposta.getCurrent() == null) {
                        finalizarErro("A API devolveu uma resposta inválida.");
                    } else {
                        exibirClima(latitude, longitude, resposta.getCurrent());
                    }
                });
            } catch (Exception e) {
                Log.e("API", "Erro ao consultar a API", e);

                runOnUiThread(() -> finalizarErro(
                        "Não foi possível consultar a API. Verifique sua conexão "
                                + "com a internet e tente novamente."));
            }
        }).start();
    }

    private void exibirClima(double latitude, double longitude, ClimaAtual clima) {
        consultaAtual = new Consulta(
                null,
                clima.getDataHoraFormatada(),
                System.currentTimeMillis(),
                latitude,
                longitude,
                enderecoAtual,
                clima.getTemperatura(),
                clima.getSensacaoTermica(),
                clima.getCondicao(),
                clima.getVelocidadeVento(),
                "",
                false
        );

        mostrarConsultaNaTela(consultaAtual);

        operacaoEmAndamento = false;
        btnObterClima.setEnabled(true);
        txtStatus.setText("Clima carregado! Escreva uma observação e salve a consulta.");
    }

    private void mostrarConsultaNaTela(Consulta consulta) {
        txtLatitude.setText(String.format(Locale.getDefault(),
                "Latitude: %.5f", consulta.getLatitude()));
        txtLongitude.setText(String.format(Locale.getDefault(),
                "Longitude: %.5f", consulta.getLongitude()));
        txtEndereco.setText("Local aproximado: " + consulta.getEndereco());
        txtTemperatura.setText("Temperatura: " + consulta.getTemperatura() + " °C");
        txtSensacao.setText("Sensação térmica: " + consulta.getSensacaoTermica() + " °C");
        txtCondicao.setText("Condição do tempo: " + consulta.getCondicao());
        txtVento.setText("Velocidade do vento: " + consulta.getVelocidadeVento() + " km/h");
        txtDataHora.setText("Data/hora: " + consulta.getDataHora());
    }

    private void finalizarErro(String mensagem) {
        operacaoEmAndamento = false;
        btnObterClima.setEnabled(true);
        consultaAtual = null;

        txtStatus.setText(mensagem);
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }

//edição e cadastro no firestore

    private void salvarConsulta() {
        if (operacaoEmAndamento) {
            return;
        }

        String observacao = edtObservacao.getText().toString().trim();
        edtObservacao.setError(null);

        if (consultaEditando == null && consultaAtual == null) {
            Toast.makeText(
                    this,
                    "Obtenha a localização e o clima antes de salvar.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (observacao.isEmpty()) {
            edtObservacao.setError("Escreva uma observação.");
            edtObservacao.requestFocus();
            return;
        }

        operacaoEmAndamento = true;
        btnSalvar.setEnabled(false);

        if (consultaEditando == null) {
            Consulta consulta = consultaAtual;
            consulta.setObservacao(observacao);
            consulta.setFavorita(chkFavorita.isChecked());

            db.collection("consultas")
                    .add(consulta)
                    .addOnSuccessListener(doc -> {
                        consulta.setId(doc.getId());
                        finalizarSalvamento("Consulta salva!");
                    })
                    .addOnFailureListener(e -> mostrarErro("salvar", e));
        } else {
            consultaEditando.setObservacao(observacao);
            consultaEditando.setFavorita(chkFavorita.isChecked());

            db.collection("consultas")
                    .document(consultaEditando.getId())
                    .set(consultaEditando)
                    .addOnSuccessListener(aVoid ->
                            finalizarSalvamento("Consulta atualizada!")
                    )
                    .addOnFailureListener(e -> mostrarErro("atualizar", e));
        }
    }

    private void finalizarSalvamento(String mensagem) {
        operacaoEmAndamento = false;
        btnSalvar.setEnabled(true);

        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();

        limparCampos();
        txtStatus.setText(mensagem);
        carregarConsultas();
    }

    private void limparCampos() {
        edtObservacao.setText("");
        edtObservacao.setError(null);
        chkFavorita.setChecked(false);

        consultaAtual = null;
        consultaEditando = null;
        enderecoAtual = "";

        txtLatitude.setText("Latitude: -");
        txtLongitude.setText("Longitude: -");
        txtEndereco.setText("Local aproximado: -");
        txtTemperatura.setText("Temperatura: -");
        txtSensacao.setText("Sensação térmica: -");
        txtCondicao.setText("Condição do tempo: -");
        txtVento.setText("Velocidade do vento: -");
        txtDataHora.setText("Data/hora: -");

        btnSalvar.setText("Salvar consulta");
    }

   //lista, filtro, adição e exclusão

    private void carregarConsultas() {
        db.collection("consultas")
                .orderBy("momento", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    listaConsultas.clear();

                    for (QueryDocumentSnapshot doc : query) {
                        Consulta consulta = doc.toObject(Consulta.class);
                        consulta.setId(doc.getId());
                        listaConsultas.add(consulta);
                    }

                    filtrarConsultas();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erro ao carregar: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void filtrarConsultas() {
        listaFiltrada.clear();

        for (Consulta consulta : listaConsultas) {
            if (!chkSomenteFavoritas.isChecked() || consulta.isFavorita()) {
                listaFiltrada.add(consulta);
            }
        }

        adapter.notifyDataSetChanged();

        if (listaFiltrada.isEmpty()) {
            txtListaVazia.setVisibility(View.VISIBLE);
            txtListaVazia.setText(chkSomenteFavoritas.isChecked()
                    ? "Nenhuma consulta favorita."
                    : "Nenhuma consulta salva ainda.");
        } else {
            txtListaVazia.setVisibility(View.GONE);
        }
    }

    // clique curto para editar
    private void editarConsulta(Consulta consulta) {
        if (operacaoEmAndamento) {
            return;
        }

        limparCampos();

        mostrarConsultaNaTela(consulta);
        edtObservacao.setText(consulta.getObservacao());
        chkFavorita.setChecked(consulta.isFavorita());

        consultaEditando = consulta;
        btnSalvar.setText("Atualizar consulta");
        txtStatus.setText("Editando a consulta de " + consulta.getDataHora() + ".");

        ScrollView scrollFormulario = findViewById(R.id.scrollFormulario);
        scrollFormulario.smoothScrollTo(0, 0);
    }

    // clique longo para excluir
    private void confirmarExclusao(Consulta consulta) {
        if (operacaoEmAndamento) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Excluir consulta")
                .setMessage("Deseja excluir a consulta de " + consulta.getDataHora()
                        + " (" + consulta.getTemperatura() + " °C, "
                        + consulta.getCondicao() + ")?")
                .setPositiveButton(
                        "Excluir",
                        (dialog, which) -> excluirConsulta(consulta)
                )
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirConsulta(Consulta consulta) {
        if (operacaoEmAndamento) {
            return;
        }

        operacaoEmAndamento = true;
        btnSalvar.setEnabled(false);

        db.collection("consultas")
                .document(consulta.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    operacaoEmAndamento = false;
                    btnSalvar.setEnabled(true);

                    if (consultaEditando != null
                            && consultaEditando.getId().equals(consulta.getId())) {
                        limparCampos();
                    }

                    Toast.makeText(
                            this,
                            "Consulta excluída!",
                            Toast.LENGTH_SHORT
                    ).show();

                    carregarConsultas();
                })
                .addOnFailureListener(e -> mostrarErro("excluir", e));
    }

    private void mostrarErro(String acao, Exception erro) {
        operacaoEmAndamento = false;
        btnSalvar.setEnabled(true);

        Toast.makeText(
                this,
                "Erro ao " + acao + ": " + erro.getMessage(),
                Toast.LENGTH_LONG
        ).show();
    }
}

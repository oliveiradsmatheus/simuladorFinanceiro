package matheus.fipp.simuladorfinanceiro;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText etValor;
    private SeekBar sbPrazo, sbJuros;
    private TextView tvPrazo, tvJuros, tvParcela;
    private double parcela, valor, juros;
    private int prazo;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        getSupportActionBar().hide();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Window janela = this.getWindow();
        janela.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

        // Binding com os componentes da interface
        etValor = findViewById(R.id.etValor);
        sbPrazo = findViewById(R.id.sbPrazo);
        sbJuros = findViewById(R.id.sbJuros);
        tvPrazo = findViewById(R.id.tvPrazo);
        tvJuros = findViewById(R.id.tvJuros);
        tvParcela = findViewById(R.id.tvParcela);

        // Recuperando dados salvos anteriormente no On Stop e atribuindo às variáveis.
        // O valor recuperado também deve ser jogado na tela (apresentado).
        SharedPreferences sharedPreferences = getSharedPreferences("config", MODE_PRIVATE);

        String texto;

        valor = sharedPreferences.getFloat("valor", 5000);
        etValor.setText("" + valor);

        juros = sharedPreferences.getFloat("juros", 2);
        sbJuros.setProgress((int)(juros*100));
        tvJuros.setText(String.format(Locale.getDefault(), "%.2f", juros));

        prazo = sharedPreferences.getInt("prazo", 12);
        sbPrazo.setProgress(prazo);
        tvPrazo.setText(String.format(Locale.getDefault(), "%d", prazo));

        calcParcela();

        // Gerando eventos
        sbPrazo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                tvPrazo.setText(String.format(Locale.getDefault(), "%d", i));
                calcParcela();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        sbJuros.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                tvJuros.setText(String.format("%s", i / 100.0));
                calcParcela();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        etValor.setOnKeyListener((v, keyCode, event) -> {
            calcParcela();
            return false;
        });
        tvParcela.setOnClickListener(e -> trocarActivity());
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Salvando os dados sempre que a aplicação passar pelo On Stop. (Antes do On Destroy)
        SharedPreferences sharedPreferences = getSharedPreferences("config", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat("valor", (float) valor);
        editor.putFloat("juros", 5f);
        editor.putInt("prazo", prazo);
        editor.commit();
    }

    private void trocarActivity() {
        Intent intent = new Intent(this, PlanilhaActivity.class);
        intent.putExtra("valor", valor);
        intent.putExtra("juros", juros);
        intent.putExtra("prazo", prazo);
        startActivity(intent);
    }

    private void calcParcela (){
        if (!etValor.getText().toString().isEmpty())
            valor = Double.parseDouble(etValor.getText().toString());
        else
            valor = 0;
        prazo = sbPrazo.getProgress();
        juros = sbJuros.getProgress()/100.0;
        if (juros != 0)
            parcela = Price.calcParcela(valor, juros, prazo);
        else
            parcela = 0;
        tvParcela.setText(String.format(Locale.getDefault(), "R$ %.2f", parcela));
    }
}
package matheus.fipp.simuladorfinanceiro;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlanilhaActivity extends AppCompatActivity {
    private TextView tvJurosPlanilha, tvValor, tvJurosTotal;
    private ListView listView;
    private double parcela, valor, juros;
    private int prazo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_planilha);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Window janela = this.getWindow();
        janela.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

        tvValor = findViewById(R.id.tvValor);
        tvJurosPlanilha = findViewById(R.id.tvJurosPlanilha);
        listView = findViewById(R.id.listView);

        valor = getIntent().getDoubleExtra("valor",0);
        juros = getIntent().getDoubleExtra("juros",0);
        prazo = getIntent().getIntExtra("prazo",0);
        tvValor.setText(String.format(Locale.getDefault(), "%.2f", valor));
        tvJurosPlanilha.setText(String.format(Locale.getDefault(), "%.2f", juros));

        parcela = Price.calcParcela(valor, juros, prazo);

        View footerView = getLayoutInflater().inflate(R.layout.footer_layout, listView, false);
        tvJurosTotal = footerView.findViewById(R.id.tvJurosTotal);
        listView.addFooterView(footerView);

        gerarPlanilhaPrice();

        // gerando evento para o List View
        listView.addHeaderView(getLayoutInflater().inflate(R.layout.header_layout, listView, false));
        // clique normal
        listView.setOnItemClickListener((adapterView, view, i, id) -> {
            Parcela p = (Parcela)adapterView.getItemAtPosition(i);
            Snackbar snack = Snackbar.make(view,
                    "Valor dos juros: R$ " +
                            String.format(Locale.getDefault(), "%.2f", p.getJuros()) +
                            "\nValor a deduzir R$ " +
                            String.format(Locale.getDefault(), "%.2f",p.getAmort()),
                    Snackbar.LENGTH_LONG);
            snack.show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_planilha, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.it_sacre) {
            Toast.makeText(this, "Alterado para o método SACRE", Toast.LENGTH_LONG).show();
            gerarPlanilhaSacre();
        } else             if (item.getItemId() == R.id.it_price) {
            Toast.makeText(this, "Alterado para o método PRICE", Toast.LENGTH_LONG).show();
            gerarPlanilhaPrice();
        }
        return super.onOptionsItemSelected(item);
    }

    private void gerarPlanilhaPrice() {
        List<Parcela> parcelaList = new ArrayList<>();
        double jurosParcela, saldoDevedor = valor, totalJuros = 0;

        for(int i = 0; i < prazo; i++) {
            jurosParcela = saldoDevedor * juros / 100;
            saldoDevedor -= parcela - jurosParcela;
            Parcela p = new Parcela(i + 1, parcela, jurosParcela, parcela - jurosParcela, saldoDevedor);
            parcelaList.add(p);
            totalJuros += jurosParcela;
        }
        ParcelaAdapter parcelaAdapter = new ParcelaAdapter(this, R.layout.item_layout, parcelaList);
        listView.setAdapter(parcelaAdapter);

        if (this.tvJurosTotal != null)
            this.tvJurosTotal.setText(String.format(Locale.getDefault(), "%.2f", totalJuros));
    }

    private void gerarPlanilhaSacre() {
        List<Parcela> parcelaList = new ArrayList<>();
        double amortizacao, jurosParcela, saldoDevedor = valor, valorParcela, totalJuros = 0;

        amortizacao = saldoDevedor/prazo;
        jurosParcela = saldoDevedor * juros / 100;
        valorParcela = amortizacao + jurosParcela;
        saldoDevedor -= amortizacao;
        Parcela p = new Parcela(1, valorParcela, jurosParcela, amortizacao, saldoDevedor);
        parcelaList.add(p);
        for (int i = 1; i < prazo && saldoDevedor > 0; i ++) {
            if (i % 3 != 0) {
                jurosParcela = saldoDevedor * juros / 100;
                amortizacao = valorParcela - jurosParcela;
            } else {
                amortizacao = saldoDevedor/(prazo - i);
                jurosParcela = saldoDevedor * juros / 100;
                valorParcela = amortizacao + jurosParcela;
            }
            saldoDevedor -= amortizacao;
            if (saldoDevedor < 0)
                saldoDevedor = 0;
            if (saldoDevedor < valorParcela) {
                jurosParcela = saldoDevedor * juros / 100;
                valorParcela = saldoDevedor + jurosParcela;
                saldoDevedor = 0;
            }
            totalJuros += jurosParcela;
            p = new Parcela(i + 1, valorParcela, jurosParcela, amortizacao, saldoDevedor);
            parcelaList.add(p);
        }

        ParcelaAdapter parcelaAdapter = new ParcelaAdapter(this, R.layout.item_layout, parcelaList);
        listView.setAdapter(parcelaAdapter);

        if (this.tvJurosTotal != null)
            this.tvJurosTotal.setText(String.format(Locale.getDefault(), "%.2f", totalJuros));
    }
}
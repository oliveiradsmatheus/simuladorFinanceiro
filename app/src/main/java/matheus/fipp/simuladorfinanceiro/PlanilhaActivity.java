package matheus.fipp.simuladorfinanceiro;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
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

public class PlanilhaActivity extends AppCompatActivity {
    private TextView tvJurosPlanilha, tvValor;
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

        tvValor = findViewById(R.id.tvValor);
        tvJurosPlanilha = findViewById(R.id.tvJurosPlanilha);
        listView = findViewById(R.id.listView);

        valor = getIntent().getDoubleExtra("valor",0);
        juros = getIntent().getDoubleExtra("juros",0);
        prazo = getIntent().getIntExtra("prazo",0);
        tvValor.setText("" +  valor);
        tvJurosPlanilha.setText("" + juros);

        parcela = Price.calcParcela(valor, juros, prazo);

        gerarPlanilhaPrice();
        //gerarPlanilhaSacre();

        // gerando evento para o List View
        listView.addHeaderView(getLayoutInflater().inflate(R.layout.header_layout, listView, false));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // clique normal
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long id) {
                Parcela p = (Parcela)adapterView.getItemAtPosition(i);
                /*Toast.makeText(PlanilhaActivity.this,
                        "Valor dos juros: R$ " +
                        String.format("%.2f", p.getJuros()) +
                        "\nValor a deduzir R$ " +
                        String.format("%.2f",p.getAmort()),
                        Toast.LENGTH_LONG).show();*/
                Snackbar snack = Snackbar.make(view,
                        "Valor dos juros: R$ " +
                                String.format("%.2f", p.getJuros()) +
                                "\nValor a deduzir R$ " +
                                String.format("%.2f",p.getAmort()),
                        Snackbar.LENGTH_LONG);
                snack.show();
            }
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
            Toast.makeText(this, "SACRE", Toast.LENGTH_LONG).show();
            gerarPlanilhaSacre();
        } else             if (item.getItemId() == R.id.it_price) {
            Toast.makeText(this, "PRICE", Toast.LENGTH_LONG).show();
            gerarPlanilhaPrice();
        }
        return super.onOptionsItemSelected(item);
    }

    private void gerarPlanilhaPrice() {
        List<Parcela> parcelaList = new ArrayList<>();
        double jurosParcela, saldoDevedor = valor;

        for(int i = 1; i <= prazo; i++) {
            jurosParcela = saldoDevedor * juros / 100;
            saldoDevedor -= parcela - jurosParcela;
            Parcela p = new Parcela(i, parcela, jurosParcela, parcela - jurosParcela, saldoDevedor);
            parcelaList.add(p);
        }
        ParcelaAdapter parcelaAdapter = new ParcelaAdapter(this, R.layout.item_layout, parcelaList);
        listView.setAdapter(parcelaAdapter);
    }

    private void gerarPlanilhaSacre() {
        List<Parcela> parcelaList = new ArrayList<>();
        double jurosParcela, saldoDevedor = valor;

        for(int i = 1; i <= prazo; i++) {
            jurosParcela = saldoDevedor * juros / 100;
            saldoDevedor -= parcela - jurosParcela;
            Parcela p = new Parcela(i + 350, parcela + 10, jurosParcela, parcela - jurosParcela, saldoDevedor);
            parcelaList.add(p);
        }
        ParcelaAdapter parcelaAdapter = new ParcelaAdapter(this, R.layout.item_layout, parcelaList);
        listView.setAdapter(parcelaAdapter);
    }
}
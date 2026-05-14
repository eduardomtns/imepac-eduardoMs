package br.com.faculdade.appandroidstudio.sorveteria.ui.carrinho;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.DialogCheckoutBinding;
import br.com.faculdade.appandroidstudio.databinding.FragmentCarrinhoBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemCarrinhoLineBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository.CarrinhoLinha;
import br.com.faculdade.appandroidstudio.sorveteria.model.Cliente;
import br.com.faculdade.appandroidstudio.sorveteria.model.ItemPedido;
import br.com.faculdade.appandroidstudio.sorveteria.model.MetodoPagamento;
import br.com.faculdade.appandroidstudio.sorveteria.ui.util.UiUtils;

/**
 * Carrinho e finalização de venda (compartilha estado com {@link VendasFragment} via repositório).
 */
public class CarrinhoFragment extends Fragment {

    private FragmentCarrinhoBinding binding;
    private SorveteriaRepository repo;
    private final CarrinhoAdapter carrinhoAdapter = new CarrinhoAdapter(this::onDelta);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCarrinhoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();

        binding.recyclerCarrinho.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerCarrinho.setAdapter(carrinhoAdapter);

        binding.btnLimpar.setOnClickListener(v -> {
            repo.carrinhoLimpar();
            atualizarCarrinho();
        });
        binding.btnFinalizar.setOnClickListener(v -> abrirCheckout());

        atualizarCarrinho();
    }

    private void onDelta(String produtoId, int delta) {
        repo.carrinhoDelta(produtoId, delta);
        atualizarCarrinho();
    }

    private void atualizarCarrinho() {
        List<CarrinhoLinha> linhas = repo.getCarrinhoLinhas();
        carrinhoAdapter.submit(linhas);
        binding.textTotal.setText(UiUtils.formatMoney(repo.getCarrinhoTotal()));
        boolean vazio = linhas.isEmpty();
        binding.textVazio.setVisibility(vazio ? View.VISIBLE : View.GONE);
        binding.recyclerCarrinho.setVisibility(vazio ? View.GONE : View.VISIBLE);
    }

    private void abrirCheckout() {
        List<CarrinhoLinha> linhas = repo.getCarrinhoLinhas();
        if (linhas.isEmpty()) {
            Toast.makeText(requireContext(), R.string.msg_carrinho_vazio, Toast.LENGTH_SHORT).show();
            return;
        }

        DialogCheckoutBinding d = DialogCheckoutBinding.inflate(getLayoutInflater());

        List<String> labels = new ArrayList<>();
        final List<String> ids = new ArrayList<>();
        labels.add(getString(R.string.pdv_cliente_balcao));
        ids.add("");
        for (Cliente c : repo.getClientes()) {
            labels.add(c.getNome() + " · " + c.getTelefone());
            ids.add(c.getId());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, labels);
        d.spinnerCliente.setAdapter(adapter);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pdv_finalizar)
                .setView(d.getRoot())
                .setPositiveButton(R.string.action_confirmar, (dialog, which) -> {
                    MetodoPagamento mp = lerPagamento(d.groupPagamento);
                    int pos = d.spinnerCliente.getSelectedItemPosition();
                    String clienteId = ids.get(pos);
                    if (clienteId != null && clienteId.isEmpty()) {
                        clienteId = null;
                    }

                    List<ItemPedido> itens = new ArrayList<>();
                    for (CarrinhoLinha l : linhas) {
                        itens.add(new ItemPedido(
                                l.produto.getId(),
                                l.produto.getNome(),
                                l.quantidade,
                                l.produto.getPreco()));
                    }
                    try {
                        repo.registrarVenda(itens, mp, clienteId);
                        atualizarCarrinho();
                        Toast.makeText(requireContext(), "Venda concluída", Toast.LENGTH_SHORT).show();
                    } catch (Exception ex) {
                        Toast.makeText(requireContext(), ex.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
    }

    private static MetodoPagamento lerPagamento(RadioGroup group) {
        int id = group.getCheckedRadioButtonId();
        if (id == R.id.radio_cartao) {
            return MetodoPagamento.CARTAO;
        }
        if (id == R.id.radio_pix) {
            return MetodoPagamento.PIX;
        }
        return MetodoPagamento.DINHEIRO;
    }

    @Override
    public void onResume() {
        super.onResume();
        atualizarCarrinho();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface CarrinhoListener {
        void delta(String produtoId, int delta);
    }

    private static final class CarrinhoAdapter extends RecyclerView.Adapter<CarrinhoAdapter.Holder> {

        private final List<CarrinhoLinha> data = new ArrayList<>();
        private final CarrinhoListener listener;

        CarrinhoAdapter(CarrinhoListener listener) {
            this.listener = listener;
        }

        void submit(List<CarrinhoLinha> list) {
            data.clear();
            data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            return new Holder(ItemCarrinhoLineBinding.inflate(inf, parent, false), listener);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            h.bind(data.get(position));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static final class Holder extends RecyclerView.ViewHolder {
            private final ItemCarrinhoLineBinding b;
            private final CarrinhoListener listener;

            Holder(ItemCarrinhoLineBinding b, CarrinhoListener listener) {
                super(b.getRoot());
                this.b = b;
                this.listener = listener;
            }

            void bind(CarrinhoLinha l) {
                b.textNome.setText(l.produto.getNome());
                b.textUnit.setText(UiUtils.formatMoney(l.produto.getPreco()) + " un.");
                b.textQtd.setText(String.valueOf(l.quantidade));
                b.textSub.setText(UiUtils.formatMoney(l.produto.getPreco() * l.quantidade));
                b.btnMenos.setOnClickListener(v -> listener.delta(l.produto.getId(), -1));
                b.btnMais.setOnClickListener(v -> listener.delta(l.produto.getId(), +1));
            }
        }
    }
}

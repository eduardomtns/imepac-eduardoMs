package br.com.faculdade.appandroidstudio.sorveteria.ui.financeiro;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import br.com.faculdade.appandroidstudio.databinding.DialogFormDespesaBinding;
import br.com.faculdade.appandroidstudio.databinding.FragmentFinanceiroBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemDespesaRowBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.model.Despesa;
import br.com.faculdade.appandroidstudio.sorveteria.ui.util.UiUtils;

public class FinanceiroFragment extends Fragment {

    private FragmentFinanceiroBinding binding;
    private SorveteriaRepository repo;
    private final DespesasAdapter adapter = new DespesasAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFinanceiroBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();
        binding.recyclerDespesas.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerDespesas.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> abrirNovaDespesa());
        atualizar();
    }

    private void atualizar() {
        binding.textVendas.setText(UiUtils.formatMoney(repo.getFaturamentoHoje()));
        binding.textDespesas.setText(UiUtils.formatMoney(repo.getTotalDespesasHoje()));
        binding.textLucro.setText(UiUtils.formatMoney(repo.getLucroEstimadoHoje()));
        adapter.submit(repo.getDespesas());
    }

    private void abrirNovaDespesa() {
        DialogFormDespesaBinding d = DialogFormDespesaBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.financeiro_nova_despesa)
                .setView(d.getRoot())
                .setPositiveButton(R.string.action_salvar, (dialog, which) -> {
                    String desc = safe(d.inputDesc.getText());
                    String valTxt = safe(d.inputValor.getText());
                    if (desc.isEmpty() || valTxt.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.msg_erro_generico, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double val;
                    try {
                        val = Double.parseDouble(valTxt.replace(",", "."));
                    } catch (NumberFormatException ex) {
                        Toast.makeText(requireContext(), R.string.msg_erro_generico, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Despesa x = new Despesa();
                    x.setDescricao(desc);
                    x.setValor(val);
                    repo.addDespesa(x);
                    atualizar();
                })
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
    }

    private static String safe(CharSequence s) {
        return s == null ? "" : s.toString().trim();
    }

    @Override
    public void onResume() {
        super.onResume();
        atualizar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static final class DespesasAdapter extends RecyclerView.Adapter<DespesasAdapter.Holder> {

        private final List<Despesa> data = new ArrayList<>();

        void submit(List<Despesa> list) {
            data.clear();
            data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            return new Holder(ItemDespesaRowBinding.inflate(inf, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Despesa d = data.get(position);
            h.b.textDesc.setText(d.getDescricao());
            h.b.textValor.setText(UiUtils.formatMoney(d.getValor()));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static final class Holder extends RecyclerView.ViewHolder {
            private final ItemDespesaRowBinding b;

            Holder(ItemDespesaRowBinding b) {
                super(b.getRoot());
                this.b = b;
            }
        }
    }
}

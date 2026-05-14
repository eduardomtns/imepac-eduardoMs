package br.com.faculdade.appandroidstudio.sorveteria.ui.clientes;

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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.DialogFormClienteBinding;
import br.com.faculdade.appandroidstudio.databinding.FragmentClientesBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemClienteRowBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.model.Cliente;
import br.com.faculdade.appandroidstudio.sorveteria.model.Pedido;
import br.com.faculdade.appandroidstudio.sorveteria.ui.util.UiUtils;

public class ClientesFragment extends Fragment {

    private FragmentClientesBinding binding;
    private SorveteriaRepository repo;
    private final ClientesAdapter adapter = new ClientesAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClientesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();
        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recycler.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> abrirCadastro(null));
        adapter.setOnOpenHistory(this::mostrarHistorico);

        recarregar();
    }

    private void recarregar() {
        adapter.submit(repo.getClientes());
    }

    private void abrirCadastro(@Nullable Cliente existente) {
        DialogFormClienteBinding d = DialogFormClienteBinding.inflate(getLayoutInflater());
        if (existente != null) {
            d.inputNome.setText(existente.getNome());
            d.inputTelefone.setText(existente.getTelefone());
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.clientes_novo)
                .setView(d.getRoot())
                .setPositiveButton(R.string.action_salvar, (dialog, which) -> {
                    String nome = safe(d.inputNome.getText());
                    String tel = safe(d.inputTelefone.getText());
                    if (nome.isEmpty() || tel.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.msg_erro_generico, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Cliente c = existente != null ? existente : new Cliente();
                    if (existente != null) {
                        c.setId(existente.getId());
                    }
                    c.setNome(nome);
                    c.setTelefone(tel);
                    repo.salvarCliente(c);
                    recarregar();
                })
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
    }

    private void mostrarHistorico(Cliente c) {
        List<Pedido> pedidos = repo.getPedidosDoCliente(c.getId());
        if (pedidos.isEmpty()) {
            Toast.makeText(requireContext(), R.string.cliente_historico + ": vazio", Toast.LENGTH_SHORT).show();
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
        StringBuilder sb = new StringBuilder();
        for (Pedido p : pedidos) {
            sb.append("• ")
                    .append(fmt.format(new Date(p.getCriadoEm())))
                    .append(" — ")
                    .append(p.getStatus().getRotulo())
                    .append(" — ")
                    .append(UiUtils.formatMoney(p.getTotal()))
                    .append('\n');
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(c.getNome())
                .setMessage(sb.toString().trim())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static String safe(CharSequence s) {
        return s == null ? "" : s.toString().trim();
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface OnCliente {
        void on(Cliente c);
    }

    private final class ClientesAdapter extends RecyclerView.Adapter<ClientesAdapter.Holder> {

        private final List<Cliente> data = new ArrayList<>();
        private OnCliente onOpenHistory;

        void setOnOpenHistory(OnCliente onOpenHistory) {
            this.onOpenHistory = onOpenHistory;
        }

        void submit(List<Cliente> list) {
            data.clear();
            data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            return new Holder(ItemClienteRowBinding.inflate(inf, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Cliente c = data.get(position);
            h.bind(c, onOpenHistory);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        final class Holder extends RecyclerView.ViewHolder {
            private final ItemClienteRowBinding b;

            Holder(ItemClienteRowBinding b) {
                super(b.getRoot());
                this.b = b;
            }

            void bind(Cliente c, OnCliente openHistory) {
                b.textNome.setText(c.getNome());
                b.textTelefone.setText(c.getTelefone());
                int n = c.getPedidoIds().size();
                b.textPedidos.setText(n + " pedidos");
                itemView.setOnClickListener(v -> {
                    if (openHistory != null) {
                        openHistory.on(c);
                    }
                });
            }
        }
    }
}

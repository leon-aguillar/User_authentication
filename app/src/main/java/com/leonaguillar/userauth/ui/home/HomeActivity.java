package com.leonaguillar.userauth.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.databinding.ActivityHomeBinding;
import com.leonaguillar.userauth.databinding.HeaderDrawerBinding;
import com.leonaguillar.userauth.ui.common.UserViewModelFactory;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;
import com.leonaguillar.userauth.ui.settings.SettingsActivity;
import com.leonaguillar.userauth.ui.welcome.WelcomeActivity;

// Tela exibida para quem está conectado
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        ActivityHomeBinding binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applyTo(binding.content);

        HomeViewModel viewModel = new ViewModelProvider(this,
                new UserViewModelFactory(UserRepository.getInstance(this))).get(HomeViewModel.class);

        HeaderDrawerBinding header = HeaderDrawerBinding.bind(binding.navigationView.getHeaderView(0));

        viewModel.getEmail().observe(this, email -> {
            binding.textEmail.setText(email);
            header.textHeaderEmail.setText(email);
        });
        viewModel.getMaskedCpf().observe(this, binding.textCpf::setText);

        viewModel.getMessage().observe(this, event -> {
            Integer message = event.consume();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getOpenWelcome().observe(this, event -> {
            if (event.consume() != null) {
                openWelcome();
            }
        });

        setUpDrawer(binding.drawerLayout, binding.toolbar, binding.navigationView, viewModel);

    }

    private void setUpDrawer(DrawerLayout drawerLayout, MaterialToolbar toolbar,
                             NavigationView navigationView, HomeViewModel viewModel) {

        toolbar.setNavigationOnClickListener(view -> drawerLayout.openDrawer(GravityCompat.START));

        navigationView.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);

            if (item.getItemId() == R.id.menu_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (item.getItemId() == R.id.menu_logout) {
                viewModel.logout();
            }

            // O item não fica marcado, porque abre outra tela
            return false;
        });

        // Com o menu aberto, o botão voltar fecha o menu em vez de sair do aplicativo
        OnBackPressedCallback closeDrawer = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawer);

        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                closeDrawer.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                closeDrawer.setEnabled(false);
            }
        });

        // Ao girar a tela, o menu reabre sem avisar o listener
        drawerLayout.post(() ->
                closeDrawer.setEnabled(drawerLayout.isDrawerOpen(GravityCompat.START)));

    }

    private void openWelcome() {

        // Limpa as telas anteriores para o botão voltar não reabrir a conta
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

    }

}

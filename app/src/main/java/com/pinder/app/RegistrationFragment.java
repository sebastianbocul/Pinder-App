package com.pinder.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pinder.app.models.NewUser;
import com.pinder.app.util.DateInputWatcher;
import com.pinder.app.util.RegistrationForm;
import com.pinder.app.util.Resource;
import com.pinder.app.util.StartScreen;
import com.pinder.app.viewmodels.AuthViewModel;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Creates a profile. With email it also creates the account; after signing in with a phone number,
 * Google or Facebook the account exists already.
 */
@AndroidEntryPoint
public class RegistrationFragment extends Fragment {
    private static final String WITH_EMAIL = "withEmail";
    @Inject
    AuthViewModel authViewModel;
    private boolean withEmail;
    private EditText name, date, email, password, repeatPassword;
    private RadioGroup radioGroup;
    private Button register;
    private DateInputWatcher dateInputWatcher;

    public static RegistrationFragment newInstance(boolean withEmail) {
        Bundle arguments = new Bundle();
        arguments.putBoolean(WITH_EMAIL, withEmail);
        RegistrationFragment fragment = new RegistrationFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        withEmail = requireArguments().getBoolean(WITH_EMAIL);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(withEmail ? R.layout.fragment_registration_email : R.layout.fragment_registration_external, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        name = view.findViewById(R.id.name);
        date = view.findViewById(R.id.date);
        radioGroup = view.findViewById(R.id.radioGroup);
        register = view.findViewById(R.id.register);
        if (withEmail) {
            email = view.findViewById(R.id.email);
            password = view.findViewById(R.id.password);
            repeatPassword = view.findViewById(R.id.repeatpassword);
        } else if (savedInstanceState == null && authViewModel.getDisplayName() != null) {
            name.setText(authViewModel.getDisplayName().split(" ")[0]);
        }
        dateInputWatcher = new DateInputWatcher(date);
        date.addTextChangedListener(dateInputWatcher);
        register.setOnClickListener(v -> register());
        authViewModel.getRegistrationResult().observe(getViewLifecycleOwner(), event -> {
            Resource<Boolean> result = event.getContentIfNotHandled();
            if (result != null) {
                showResult(result);
            }
        });
    }

    private void register() {
        String dateOfBirth = date.getText().toString();
        String error = RegistrationForm.getProfileError(name.getText().toString(), getSex(), dateOfBirth, dateInputWatcher.isComplete());
        if (error == null && withEmail) {
            error = RegistrationForm.getAccountError(email.getText().toString(), password.getText().toString(), repeatPassword.getText().toString());
        }
        if (error != null) {
            Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            return;
        }
        register.setEnabled(false);
        NewUser user = new NewUser(name.getText().toString(), getSex(), dateOfBirth);
        if (withEmail) {
            authViewModel.register(email.getText().toString(), password.getText().toString(), user);
        } else {
            authViewModel.createProfile(user);
        }
    }

    @Nullable
    private String getSex() {
        RadioButton selected = radioGroup.findViewById(radioGroup.getCheckedRadioButtonId());
        return selected == null ? null : selected.getText().toString();
    }

    private void showResult(Resource<Boolean> result) {
        register.setEnabled(true);
        if (result.status == Resource.Status.ERROR) {
            Toast.makeText(getContext(), result.message, Toast.LENGTH_SHORT).show();
        } else if (authViewModel.isSignedIn()) {
            Toast.makeText(getContext(), "Register successful!", Toast.LENGTH_SHORT).show();
            StartScreen.open(requireActivity());
        }
    }
}

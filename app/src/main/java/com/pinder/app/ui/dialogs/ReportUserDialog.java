package com.pinder.app.ui.dialogs;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDialogFragment;

import com.pinder.app.R;
import com.pinder.app.viewmodels.ReportViewModel;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ReportUserDialog extends AppCompatDialogFragment {
    private static final String USER_ID = "userId";
    @Inject
    public ReportViewModel reportViewModel;
    private EditText editText;

    public static ReportUserDialog newInstance(String userId) {
        Bundle arguments = new Bundle();
        arguments.putString(USER_ID, userId);
        ReportUserDialog dialog = new ReportUserDialog();
        dialog.setArguments(arguments);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_report, null);
        editText = view.findViewById(R.id.report_text);
        builder.setView(view)
                .setMessage("Please write report message")
                .setCancelable(false)
                .setTitle("Report user")
                .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                })
                .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean sent = reportViewModel.reportUser(getArguments().getString(USER_ID), editText.getText().toString());
                        Toast.makeText(getContext(), sent ? "User reported :(" : "Not sent: the message was empty", Toast.LENGTH_SHORT).show();
                    }
                });
        return builder.create();
    }
}

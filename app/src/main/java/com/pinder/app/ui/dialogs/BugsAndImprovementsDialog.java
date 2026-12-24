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
public class BugsAndImprovementsDialog extends AppCompatDialogFragment {
    @Inject
    public ReportViewModel reportViewModel;
    private EditText editText;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_bugs_improvements, null);
        editText = view.findViewById(R.id.report_text);
        builder.setView(view)
                .setMessage("Please write a message")
                .setCancelable(false)
                .setTitle("Bugs and improvements")
                .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                })
                .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean sent = reportViewModel.reportProblem(editText.getText().toString());
                        Toast.makeText(getContext(), sent ? "Message sent!" : "Not sent: the message was empty", Toast.LENGTH_SHORT).show();
                    }
                });
        return builder.create();
    }
}

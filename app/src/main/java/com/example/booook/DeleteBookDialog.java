package com.example.booook;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;


public class DeleteBookDialog extends DialogFragment {

    public interface Listener {
        void onDeleteConfirmed();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        return new AlertDialog.Builder(requireActivity())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    ((Listener) requireActivity()).onDeleteConfirmed();
                })
                .setNegativeButton(R.string.no, null)
                .create();
    }
}
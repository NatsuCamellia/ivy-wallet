package com.ivy.importdata.csvimport.flow.instructions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ivy.ui.R

@Composable
internal fun IvyWalletSteps() {
    InstructionStep(
        number = 1,
        title = stringResource(R.string.export_data),
        description = stringResource(
            R.string.import_ivy_step_backup,
            stringResource(R.string.backup_data),
            stringResource(R.string.export_to_csv),
        ),
    )
    UploadFileStep(
        stepNumber = 2,
        text = stringResource(R.string.import_ivy_upload),
    )
}

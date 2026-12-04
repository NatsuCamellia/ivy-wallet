package com.ivy.transaction

/** One-shot outcomes the screen reacts to once, e.g. with haptic feedback. */
sealed interface EditTransactionEffect {
    /** A save the user asked for went through. */
    data object SaveSucceeded : EditTransactionEffect

    /** A save the user asked for failed validation. */
    data object SaveRejected : EditTransactionEffect
}

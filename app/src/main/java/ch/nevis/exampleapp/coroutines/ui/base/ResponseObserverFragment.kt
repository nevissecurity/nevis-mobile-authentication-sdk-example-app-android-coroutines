/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.ui.base

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import ch.nevis.exampleapp.coroutines.NavigationGraphDirections
import ch.nevis.exampleapp.coroutines.common.error.ErrorHandlerChain
import ch.nevis.exampleapp.coroutines.domain.model.error.BusinessException
import ch.nevis.exampleapp.coroutines.domain.model.operation.Operation
import ch.nevis.exampleapp.coroutines.domain.model.response.AuthenticationCompletedResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.CancelledResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.ChangePasswordResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.ChangePinResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.CompletedResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.EnrollPasswordResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.EnrollPinResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.ErrorResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.Response
import ch.nevis.exampleapp.coroutines.domain.model.response.SelectAccountResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.SelectAuthenticatorResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.TransactionConfirmationResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.VerifyBiometricResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.VerifyDevicePasscodeResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.VerifyFingerprintResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.VerifyPasswordResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.VerifyPinResponse
import ch.nevis.exampleapp.coroutines.ui.credential.model.CredentialViewMode
import ch.nevis.exampleapp.coroutines.ui.credential.parameter.PasswordNavigationParameter
import ch.nevis.exampleapp.coroutines.ui.credential.parameter.PinNavigationParameter
import ch.nevis.exampleapp.coroutines.ui.result.parameter.ResultNavigationParameter
import ch.nevis.exampleapp.coroutines.ui.selectAccount.parameter.SelectAccountNavigationParameter
import ch.nevis.exampleapp.coroutines.ui.selectAuthenticator.parameter.SelectAuthenticatorNavigationParameter
import ch.nevis.exampleapp.coroutines.ui.transactionConfirmation.parameter.TransactionConfirmationNavigationParameter
import ch.nevis.exampleapp.coroutines.ui.verifyUser.model.VerifyUserViewMode
import ch.nevis.exampleapp.coroutines.ui.verifyUser.parameter.VerifyUserNavigationParameter
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * Base, abstract fragment implementation for fragments those process [Response] objects sent by view model
 * or use-case layer. It covers handling almost all known [Response] objects, it is strongly suggest to implement
 * this class when creating a new view that may start an operation or represent an operation step.
 */
abstract class ResponseObserverFragment : Fragment() {

    /**
     * The abstract declaration of a view model. The implementations have to provide their own view model.
     */
    protected abstract val viewModel: OperationViewModel

    /**
     * An instance of a [ErrorHandlerChain] implementation. Received errors will be passed to this error
     * handler chain instance.
     */
    @Inject
    lateinit var errorHandlerChain: ErrorHandlerChain

    //region Fragment

    /** @suppress */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Collect the responses of the view model while the view is at least STARTED. The collection is
        // cancelled when the view is stopped and restarted when it is started again; responses emitted in
        // the meantime are buffered by the view model and processed once the collection restarts.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.responses.collect {
                    processResponse(it)
                }
            }
        }
    }
    //endregion

    //region Protected Interface

    /**
     * Processes a [Response] object.
     *
     * @param response The [Response] object to process.
     */
    protected open fun processResponse(response: Response) {
        val navController = findNavController()

        when (response) {
            is SelectAuthenticatorResponse -> {
                val action = NavigationGraphDirections.actionGlobalSelectAuthenticatorFragment(
                    SelectAuthenticatorNavigationParameter(response.authenticatorItems)
                )
                navController.navigate(action)
            }

            is SelectAccountResponse -> {
                val navigationParameter = SelectAccountNavigationParameter(
                    response.operation,
                    response.accounts,
                    response.transactionConfirmationMessage
                )
                val action =
                    NavigationGraphDirections.actionGlobalSelectAccountFragment(navigationParameter)
                navController.navigate(action)
            }

            is TransactionConfirmationResponse -> {
                val navigationParameter = TransactionConfirmationNavigationParameter(
                    response.account,
                    response.transactionConfirmationMessage
                )
                val action = NavigationGraphDirections.actionGlobalTransactionConfirmationFragment(navigationParameter)
                navController.navigate(action)
            }

            is EnrollPinResponse -> {
                val navigationParameter = PinNavigationParameter(
                    CredentialViewMode.ENROLLMENT,
                    lastRecoverableError = response.lastRecoverableError
                )
                val action = NavigationGraphDirections.actionGlobalCredentialFragment(navigationParameter)
                navController.navigate(action)
            }

            is EnrollPasswordResponse -> {
                val navigationParameter = PasswordNavigationParameter(
                    CredentialViewMode.ENROLLMENT,
                    lastRecoverableError = response.lastRecoverableError
                )
                val action = NavigationGraphDirections.actionGlobalCredentialFragment(navigationParameter)
                navController.navigate(action)
            }

            is VerifyPinResponse -> {
                val navigationParameter = PinNavigationParameter(
                    CredentialViewMode.VERIFICATION,
                    pinAuthenticatorProtectionStatus = response.pinAuthenticatorProtectionStatus
                )
                val action = NavigationGraphDirections.actionGlobalCredentialFragment(navigationParameter)
                navController.navigate(action)
            }

            is VerifyPasswordResponse -> {
                val navigationParameter = PasswordNavigationParameter(
                    CredentialViewMode.VERIFICATION,
                    passwordAuthenticatorProtectionStatus = response.passwordAuthenticatorProtectionStatus
                )
                val action = NavigationGraphDirections.actionGlobalCredentialFragment(navigationParameter)
                navController.navigate(action)
            }

            is VerifyFingerprintResponse -> {
                val action = NavigationGraphDirections.actionGlobalVerifyUserFragment(
                    VerifyUserNavigationParameter(
                        VerifyUserViewMode.FINGERPRINT,
                        response.authenticatorTitleResId
                    )
                )
                navController.navigate(action)
            }

            is VerifyBiometricResponse -> {
                val action = NavigationGraphDirections.actionGlobalVerifyUserFragment(
                    VerifyUserNavigationParameter(
                        VerifyUserViewMode.BIOMETRIC,
                        response.authenticatorTitleResId
                    )
                )
                navController.navigate(action)
            }

            is VerifyDevicePasscodeResponse -> {
                val action = NavigationGraphDirections.actionGlobalVerifyUserFragment(
                    VerifyUserNavigationParameter(
                        VerifyUserViewMode.DEVICE_PASSCODE,
                        response.authenticatorTitleResId
                    )
                )
                navController.navigate(action)
            }

            is ChangePinResponse -> {
                val navigationParameter = PinNavigationParameter(
                    CredentialViewMode.CHANGE,
                    response.lastRecoverableError,
                    response.pinAuthenticatorProtectionStatus
                )
                val action = NavigationGraphDirections.actionGlobalCredentialFragment(navigationParameter)
                navController.navigate(action)
            }

            is ChangePasswordResponse -> {
                val navigationParameter = PasswordNavigationParameter(
                    CredentialViewMode.CHANGE,
                    response.lastRecoverableError,
                    response.passwordAuthenticatorProtectionStatus
                )
                val action = NavigationGraphDirections.actionGlobalCredentialFragment(navigationParameter)
                navController.navigate(action)
            }

            is CompletedResponse -> {
                viewModel.finishOperation()
                val navigationParameter =
                    ResultNavigationParameter.forSuccessfulOperation(response.operation)
                val action =
                    NavigationGraphDirections.actionGlobalResultFragment(navigationParameter)
                navController.navigate(action)
            }

            is AuthenticationCompletedResponse -> {
                viewModel.finishOperation()
                when (response.forOperation) {
                    Operation.DEREGISTRATION -> {
                        viewModel.deregister(
                            response.username,
                            response.authorizationProvider
                        )
                    }

                    else -> {
                        val navigationParameter =
                            ResultNavigationParameter.forSuccessfulOperation(Operation.AUTHENTICATION)
                        val action =
                            NavigationGraphDirections.actionGlobalResultFragment(navigationParameter)
                        navController.navigate(action)
                    }
                }
            }

            is CancelledResponse -> {
                val navigationParameter =
                    ResultNavigationParameter.forCancelledOperation(response.operation)
                val action =
                    NavigationGraphDirections.actionGlobalResultFragment(navigationParameter)
                navController.navigate(action)
            }

            is ErrorResponse -> {
                viewModel.finishOperation()
                errorHandlerChain.handle(response.cause)
            }

            else -> {
                errorHandlerChain.handle(BusinessException.invalidState())
            }
        }
    }
    //endregion
}

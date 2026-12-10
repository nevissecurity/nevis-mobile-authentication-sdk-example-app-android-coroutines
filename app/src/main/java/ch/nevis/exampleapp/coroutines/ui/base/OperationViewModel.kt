/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.nevis.exampleapp.coroutines.domain.model.response.ErrorResponse
import ch.nevis.exampleapp.coroutines.domain.model.response.Response
import ch.nevis.exampleapp.coroutines.domain.usecase.DeregisterUseCase
import ch.nevis.exampleapp.coroutines.domain.usecase.FinishOperationUseCase
import ch.nevis.mobile.sdk.api.authorization.AuthorizationProvider
import javax.inject.Inject
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Base, abstract view model implementation for view models those deal with operations.
 */
abstract class OperationViewModel : ViewModel() {

    //region Properties
    /**
     * Internal [Channel] that buffers the [Response] objects created by the business logic until the UI
     * collects them.
     *
     * It is unbounded, so [Channel.trySend] never fails while the channel is open, and no [Response] is lost
     * while the UI is not collecting (e.g. while the app is in the background).
     */
    private val responseChannel = Channel<Response>(Channel.UNLIMITED)

    /**
     * A [Flow] of [Response] objects created by the business logic, to be collected by the fragment that
     * belongs to this view model.
     *
     * The [Response] objects are one-off events: each of them is delivered to exactly one collector, exactly
     * once. Responses emitted while there is no collector are buffered and delivered when collection
     * (re)starts, so the UI should collect this flow in a lifecycle-aware way, e.g. with
     * [androidx.lifecycle.repeatOnLifecycle], see [ResponseObserverFragment].
     */
    val responses: Flow<Response> = responseChannel.receiveAsFlow()

    /**
     * An instance of a [FinishOperationUseCase] implementation.
     */
    @Inject
    lateinit var finishOperationUseCase: FinishOperationUseCase

    /**
     * An instance of a [DeregisterUseCase] implementation.
     */
    @Inject
    lateinit var deregisterUseCase: DeregisterUseCase

    /**
     * Common [CoroutineExceptionHandler] error handler implementation that can be used by the subclasses of this abstract view model.
     */
    protected val errorHandler = CoroutineExceptionHandler { _, throwable ->
        emitResponse(ErrorResponse(throwable))
    }
    //endregion

    //region ViewModel

    /** @suppress */
    override fun onCleared() {
        super.onCleared()
        responseChannel.close()
    }
    //endregion

    //region Public Interface

    /**
     * Finishes operation with the given operation identifier.
     */
    fun finishOperation() {
        viewModelScope.launch(errorHandler) {
            finishOperationUseCase.execute()
        }
    }

    /**
     * Starts deregistration of a username/account.
     *
     * @param username The username that identifies the account to be deregistered.
     * @param authorizationProvider An [AuthorizationProvider] object that is used for authentication during the deregistration.
     */
    fun deregister(username: String?, authorizationProvider: AuthorizationProvider?) {
        viewModelScope.launch(errorHandler) {
            val response = deregisterUseCase.execute(username, authorizationProvider)
            emitResponse(response)
        }
    }
    //endregion

    //region Protected Interface

    /**
     * Emits a [Response] to the [responses] flow, so that it is delivered to the UI.
     *
     * This function does not suspend: it uses [Channel.trySend], so it can also be called from non-suspending
     * contexts like [errorHandler]. As the underlying channel is unbounded, sending only fails after the view
     * model has been cleared, in which case there is no UI to deliver the [Response] to anyway.
     *
     * @param response The [Response] object to emit.
     */
    protected fun emitResponse(response: Response) {
        responseChannel.trySend(response)
    }
    //endregion
}

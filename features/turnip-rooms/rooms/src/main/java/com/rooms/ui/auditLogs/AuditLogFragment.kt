package com.rooms.ui.auditLogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_audit_logs.*

class AuditLogFragment : BaseNavFragment() {

    private val viewModel: AuditLogsViewModel by viewModels()
    private val args : AuditLogFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_audit_logs,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObservers()
        if (args.isClub) {
            viewModel.getAuditLogsClub(args.id,1)
        } else {
            viewModel.getAuditLogs(args.id,1)
        }
    }

    private fun initObservers() {
        viewModel.auditLogs.observe(viewLifecycleOwner,{
            when (it) {
                is Success<Any> -> {

                }
                else -> {

                }
            }
        })

    }

    private fun initView() {
         back_icon.setOnClickListener {
             findNavController().popBackStack()
         }

    }


}
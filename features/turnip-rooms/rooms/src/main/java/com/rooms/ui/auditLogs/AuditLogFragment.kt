package com.rooms.ui.auditLogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.audit.AuditData
import com.rooms.network.data.audit.AuditDataResponse
import com.rooms.ui.BaseNavFragment
import gg.turnip.streamer.network.remote.Success

class AuditLogFragment : BaseNavFragment(R.layout.fragment_audit_logs) {

    private val viewModel: AuditLogsViewModel by viewModels()
    private val args : AuditLogFragmentArgs by navArgs()

    private var fetchedPageIndex = 0
    private var mAdapter : AuditLogsAdapter? = null
    private val populatedItems : MutableMap<Int,AuditData> = mutableMapOf()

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
        fetchAuditData()
    }

    private fun fetchAuditData() {
        fetchedPageIndex++
        if (args.isClub) {
            viewModel.getAuditLogsClub(args.id, fetchedPageIndex)
        } else {
            viewModel.getAuditLogs(args.id, fetchedPageIndex)
        }
    }

    private fun initObservers() {
        viewModel.auditLogs.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AuditDataResponse> -> {
                    populateAuditData(it.data.data)
                }
                else -> {

                }
            }
        }

    }

    private fun populateAuditData(data: AuditData) {
        populatedItems[data.page] = data
        if (mAdapter == null) {
            mAdapter = AuditLogsAdapter(requireContext(), getLogsListForView(), object : AuditLogActions {
                override fun fetchNext() {
                    fetchAuditData()
                }
            })
            val audit_logs_view = view?.findViewById<RecyclerView>(R.id.audit_logs_view)
            audit_logs_view?.layoutManager = LinearLayoutManager(requireContext())
            audit_logs_view?.adapter = mAdapter
        } else {
            mAdapter?.updateLogs(getLogsListForView())
        }
    }

    private fun getLogsListForView(): MutableList<LogTypeData> {
        val list : MutableList<LogTypeData> = mutableListOf()
        for (i in 1 until populatedItems.size + 1) {
            populatedItems[i]?.activityLogs?.forEach {
                list.add(LogTypeData(LogType.ACTIVITY_LOG,it))
            }
            if (i == populatedItems.size && populatedItems[i] != null && populatedItems[i]!!.hasNextPage) {
                list.add(LogTypeData(LogType.FIND_NEXT,null))
            }
        }

        return list
    }

    private fun initView() {
         view?.findViewById<View>(R.id.back_icon)?.setOnClickListener {
             findNavController().popBackStack()
         }
    }
}
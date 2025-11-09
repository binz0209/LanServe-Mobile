package com.example.lanserve.adapters;

import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lanserve.R;
import com.example.lanserve.models.Message;
import com.example.lanserve.utils.AuthManager;

import java.util.ArrayList;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_TEXT = 0;
    private static final int TYPE_PROPOSAL = 1;

    private final List<Message> messages = new ArrayList<>();
    private final String currentUserId;
    private final Listener listener;
    private boolean isProjectOwner = false;

    public interface Listener {
        void onAcceptProposal(String proposalId);
        void onRejectProposal(String proposalId);
        void onEditProposal(String proposalId);
    }

    public MessageAdapter(String currentUserId, Listener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setIsProjectOwner(boolean isOwner) {
        this.isProjectOwner = isOwner;
        notifyDataSetChanged();
    }

    public void setMessages(List<Message> newMessages) {
        messages.clear();
        if (newMessages != null) messages.addAll(newMessages);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_PROPOSAL) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_proposal, parent, false);
            return new ProposalVH(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
            return new TextVH(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message msg = messages.get(position);
        if (holder instanceof ProposalVH) {
            ProposalVH vh = (ProposalVH) holder;
            ProposalData data = parseProposalData(msg.getText());
            vh.tvTitle.setText(data.projectTitle != null ? data.projectTitle : "Đề xuất");
            vh.tvSender.setText(data.sender != null ? ("Người gửi: " + data.sender) : "");
            vh.tvMessage.setText(data.body != null ? data.body : "");
            vh.tvPrice.setText(data.price != null ? ("Giá đề xuất: " + data.price) : "");
            // Configure actions based on role
            boolean showActions = true;
            if (data.status != null && !"Pending".equalsIgnoreCase(data.status)) {
                // Only show status text, hide all actions
                vh.btnAccept.setVisibility(View.GONE);
                vh.btnReject.setVisibility(View.GONE);
                vh.btnEdit.setVisibility(View.GONE);
                vh.tvStatus.setVisibility(View.VISIBLE);
                if ("Cancelled".equalsIgnoreCase(data.status)) {
                    vh.tvStatus.setText("Đề xuất đã hủy");
                } else if ("Rejected".equalsIgnoreCase(data.status)) {
                    vh.tvStatus.setText("Đề xuất đã bị từ chối");
                } else if ("Accepted".equalsIgnoreCase(data.status)) {
                    vh.tvStatus.setText("Đề xuất đã được chấp nhận");
                } else {
                    vh.tvStatus.setText("" + data.status);
                }
                showActions = false;
            } else {
                vh.tvStatus.setVisibility(View.GONE);
                vh.btnAccept.setVisibility(isProjectOwner ? View.VISIBLE : View.GONE);
                vh.btnReject.setVisibility(View.VISIBLE);
                vh.btnEdit.setVisibility(View.VISIBLE);
                if (isProjectOwner) {
                    if (vh.btnReject instanceof android.widget.Button) ((android.widget.Button) vh.btnReject).setText("Từ chối");
                } else {
                    if (vh.btnReject instanceof android.widget.Button) ((android.widget.Button) vh.btnReject).setText("Hủy đề xuất");
                }
            }

            vh.btnAccept.setOnClickListener(v -> { if (listener != null && data.proposalId != null) listener.onAcceptProposal(data.proposalId); });
            vh.btnReject.setOnClickListener(v -> { if (listener != null && data.proposalId != null) listener.onRejectProposal(data.proposalId); });
            vh.btnEdit.setOnClickListener(v -> { if (listener != null && data.proposalId != null) listener.onEditProposal(data.proposalId); });
        } else if (holder instanceof TextVH) {
            TextVH vh = (TextVH) holder;
            String raw = msg.getText() != null ? msg.getText() : "";
            raw = raw.replaceAll("(?is)<script[^>]*>.*?</script>", "");
            raw = raw.replaceAll("(?is)<style[^>]*>.*?</style>", "");
            CharSequence spanned = HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_COMPACT);
            String plain = spanned.toString().replaceAll("(?is)<[^>]+>", "").trim();
            vh.tvMessage.setText(plain);
            vh.tvMessage.setMovementMethod(LinkMovementMethod.getInstance());
            vh.tvMessage.setTextAlignment(msg.getSenderId() != null && msg.getSenderId().equals(currentUserId)
                    ? View.TEXT_ALIGNMENT_TEXT_END : View.TEXT_ALIGNMENT_TEXT_START);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    @Override
    public int getItemViewType(int position) {
        String text = messages.get(position).getText();
        if (text != null && text.contains("proposal-card")) return TYPE_PROPOSAL;
        return TYPE_TEXT;
    }

    static class TextVH extends RecyclerView.ViewHolder {
        TextView tvMessage;
        TextVH(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
        }
    }

    static class ProposalVH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSender, tvMessage, tvPrice, tvStatus;
        View btnAccept, btnReject, btnEdit;
        ProposalVH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSender = itemView.findViewById(R.id.tvSender);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }

    private static class ProposalData {
        String proposalId;
        String projectId;
        String projectTitle;
        String price;
        String sender;
        String body;
        String status;
    }

    private ProposalData parseProposalData(String raw) {
        ProposalData data = new ProposalData();
        if (raw == null) return data;
        // Extract attributes like data-proposal-id, data-project-id
        data.proposalId = extractAttr(raw, "data-proposal-id");
        data.projectId = extractAttr(raw, "data-project-id");
        // Extract title/body/price from common phrases
        data.projectTitle = extractTextAfter(raw, ">Đề xuất cho dự án:");
        data.sender = extractTextAfter(raw, ">Người gửi:");
        data.price = extractTextAfter(raw, ">Giá đề xuất:");
        data.body = extractBetween(raw, "white-space:pre-wrap", "</div>");
        if (data.body != null) {
            CharSequence sp = HtmlCompat.fromHtml(data.body, HtmlCompat.FROM_HTML_MODE_COMPACT);
            data.body = sp.toString().replaceAll("(?is)<[^>]+>", "").trim();
        }
        // Extract proposal status if available (data-status) or in text
        data.status = extractAttr(raw, "data-status");
        if ((data.status == null || data.status.isEmpty()) && raw.toLowerCase().contains("trạng thái:")) {
            int i = raw.toLowerCase().indexOf("trạng thái:");
            String sub = raw.substring(i + 11);
            int e = sub.indexOf("<");
            if (e > 0) data.status = sub.substring(0, e).trim();
        }
        return data;
    }

    private String extractAttr(String src, String name) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(name+"='(.*?)'").matcher(src);
        return m.find() ? m.group(1) : null;
    }

    private String extractTextAfter(String src, String marker) {
        int i = src.indexOf(marker);
        if (i < 0) return null;
        String sub = src.substring(i + marker.length());
        int end = sub.indexOf("</div>");
        String val = end > 0 ? sub.substring(0, end) : sub;
        CharSequence sp = HtmlCompat.fromHtml(val, HtmlCompat.FROM_HTML_MODE_COMPACT);
        return sp.toString().replaceAll("(?is)<[^>]+>", "").trim();
    }

    private String extractBetween(String src, String startMarker, String endTag) {
        int i = src.indexOf(startMarker);
        if (i < 0) return null;
        String sub = src.substring(i);
        int gt = sub.indexOf(">");
        if (gt < 0) return null;
        String body = sub.substring(gt + 1);
        int end = body.indexOf(endTag);
        return end > 0 ? body.substring(0, end) : body;
    }
}



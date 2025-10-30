package org.example.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.util.Objects;

public class ChatController {

    @FXML private ListView<Contact> contactList;
    @FXML private VBox chatPane;
    @FXML private TextField messageField;
    @FXML private ScrollPane chatScrollPane;
    @FXML private Label chatTitleLabel;
    @FXML private Label chatSubtitleLabel;
    @FXML private HBox replyPreviewPane;

    // Dữ liệu mẫu (thêm isOnline)
    private ObservableList<Contact> contacts = FXCollections.observableArrayList(
            new Contact("Cloud ", "Bạn: kkk.docx", "", "00:07", 0, false, true),
            new Contact("Mìe Team (Pg-Pb...", "Hà Thu Uyên: cầm 1 MC...", "https://i.pravatar.cc/50?img=5", "7 phút", 7, true, false), // Online
             new Contact("Show, pb, pg", "Văn Phước: Đã đủ ạ!", "https://i.pravatar.cc/50?img=8", "46 phút", 0, false, false)
        
    );

    private Image currentReceiverAvatar = null;
    private final String cloudIconUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Circle-icons-cloud.svg/1024px-Circle-icons-cloud.svg.png";


    @FXML
    public void initialize() {
        // --- 1. Cấu hình ListView tùy chỉnh ---
        contactList.setItems(contacts);
        contactList.setCellFactory(param -> new ContactListCell());

        // --- 2. Xử lý khi chọn một liên hệ ---
        contactList.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Cập nhật header
                chatTitleLabel.setText(newSelection.getName());
                chatSubtitleLabel.setText(newSelection.isCloud() ? "Lưu và đồng bộ dữ liệu..." : (newSelection.isOnline() ? "Đang hoạt động" : "Truy cập 3 giờ trước"));

                // Lưu avatar
                if (!newSelection.isCloud() && newSelection.getAvatarUrl() != null && !newSelection.getAvatarUrl().isEmpty()) {
                    currentReceiverAvatar = new Image(newSelection.getAvatarUrl(), true);
                } else {
                    currentReceiverAvatar = null;
                }
                
                chatPane.getChildren().clear();
                loadConversation(newSelection);
            }
        });

        chatPane.heightProperty().addListener((obs, oldVal, newVal) -> chatScrollPane.setVvalue(1.0));
        contactList.getSelectionModel().selectFirst();
    }

    private void loadConversation(Contact contact) {
        addDateSeparator("22:53 22/10/2025");
        
        if (contact.isCloud()) {
            addMessage("CHU [...]NG 3 - QUY PHA [...]m PhA [...].pptx", false, MessageType.FILE);
            addMessage("Hôm nay", false, MessageType.DATE_SEPARATOR);
            addMessage("Ôn Triết Học.docx", true, MessageType.FILE);
        } else {
            addMessage("Chào bạn, đây là tin nhắn nhận.", false, MessageType.TEXT);
            addMessage("Chào, đây là tin nhắn gửi đi. Nội dung này đủ dài để có thể tự động ngắt dòng và kiểm tra tính năng wrap-text.", true, MessageType.TEXT);
            addMessage("Đây là tin nhắn thứ 2 từ tôi.", true, MessageType.TEXT);
        }
    }

    @FXML
    private void handleSend() {
        String message = messageField.getText();
        if (!message.isEmpty()) {
            addMessage(message, true, MessageType.TEXT);
            messageField.clear();
        }
    }
    
    private enum MessageType {
        TEXT,
        FILE,
        DATE_SEPARATOR
    }

    private void addMessage(String content, boolean sentByMe, MessageType type) {
        if (type == MessageType.DATE_SEPARATOR) {
            addDateSeparator(content);
            return;
        }

        Node messageNode;
        if (type == MessageType.FILE) {
            messageNode = createFileBubble(content, sentByMe);
        } else {
            Label messageLabel = new Label(content);
            messageLabel.getStyleClass().add("chat-bubble");
            messageLabel.getStyleClass().add(sentByMe ? "bubble-sent" : "bubble-received");
            messageNode = messageLabel;
        }

        HBox messageRow = new HBox(10);
        messageRow.setPadding(new Insets(0, 0, 0, 10));

        if (sentByMe) {
            messageRow.setAlignment(Pos.CENTER_RIGHT);
            VBox sentMessageContainer = new VBox(2);
            sentMessageContainer.setAlignment(Pos.CENTER_RIGHT);
            
            Label statusLabel = new Label("Đã gửi ✓");
            statusLabel.getStyleClass().add("message-status");
            
            sentMessageContainer.getChildren().addAll(messageNode, statusLabel);
            messageRow.getChildren().add(sentMessageContainer);
        } else {
            messageRow.setAlignment(Pos.TOP_LEFT);
            Circle avatar = new Circle(15);
            if (currentReceiverAvatar != null) {
                avatar.setFill(new ImagePattern(currentReceiverAvatar));
            } else {
                avatar.setFill(Color.LIGHTGRAY);
            }
            messageRow.getChildren().addAll(avatar, messageNode);
        }

        chatPane.getChildren().add(messageRow);
    }
    
    private Node createFileBubble(String fileName, boolean sentByMe) {
        HBox fileBubble = new HBox(10);
        fileBubble.getStyleClass().add("file-bubble");

        VBox iconContainer = new VBox();
        iconContainer.getStyleClass().add("file-bubble-icon");
        SVGPath fileIcon = new SVGPath();
        fileIcon.setContent("M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zM13 9V3.5L18.5 9H13z");
        fileIcon.getStyleClass().add("svg-path");
        iconContainer.getChildren().add(fileIcon);

        VBox fileInfo = new VBox(2);
        fileInfo.getStyleClass().add("file-info");
        Label nameLabel = new Label(fileName);
        Label sizeLabel = new Label("25.4 MB · Đã có trên Cloud");
        sizeLabel.getStyleClass().add("file-size");
        fileInfo.getChildren().addAll(nameLabel, sizeLabel);
        
        fileBubble.getChildren().addAll(iconContainer, fileInfo);
        return fileBubble;
    }

    private void addDateSeparator(String date) {
        HBox separatorPane = new HBox();
        separatorPane.getStyleClass().add("chat-date-separator");
        Label dateLabel = new Label(date.toUpperCase());
        separatorPane.getChildren().add(dateLabel);
        chatPane.getChildren().add(separatorPane);
    }

    @FXML
    private void handleCancelReply() {
        replyPreviewPane.setVisible(false);
        replyPreviewPane.setManaged(false);
    }

    // --- LỚP NỘI (INNER CLASS) CHO ĐỐI TƯỢNG CONTACT ---
    private static class Contact {
        private final String name, lastMessage, avatarUrl, timestamp;
        private final int unreadCount;
        private final boolean isOnline, isCloud;

        public Contact(String name, String lastMessage, String avatarUrl, String timestamp, int unreadCount, boolean isOnline, boolean isCloud) {
            this.name = name;
            this.lastMessage = lastMessage;
            this.avatarUrl = avatarUrl;
            this.timestamp = timestamp;
            this.unreadCount = unreadCount;
            this.isOnline = isOnline;
            this.isCloud = isCloud;
        }

        public String getName() { return name; }
        public String getLastMessage() { return lastMessage; }
        public String getAvatarUrl() { return avatarUrl; }
        public String getTimestamp() { return timestamp; }
        public int getUnreadCount() { return unreadCount; }
        public boolean isOnline() { return isOnline; }
        public boolean isCloud() { return isCloud; }
    }


    // --- LỚP NỘI (INNER CLASS) CHO LISTCELL TÙY CHỈNH (NÂNG CẤP) ---
    private class ContactListCell extends ListCell<Contact> {
        private HBox hbox = new HBox(12); // Tăng khoảng cách
        
        // **NÂNG CẤP: Dùng StackPane để chồng avatar và chấm online**
        private StackPane avatarStack = new StackPane();
        private Circle avatarCircle = new Circle(25); // Bán kính 25px
        private ImageView avatarCloud = new ImageView();
        private Circle onlineIndicator = new Circle(7); // Chấm online
        
        private VBox infoVBox = new VBox();
        private Label nameLabel = new Label();
        private Label messageLabel = new Label();
        
        private Region spacer = new Region();
        
        private VBox metaVBox = new VBox();
        private Label timeLabel = new Label();
        private Label unreadLabel = new Label();

        public ContactListCell() {
            super();
            // --- Cấu hình Avatar Stack ---
            avatarCloud.setFitHeight(50);
            avatarCloud.setFitWidth(50);
            try {
                avatarCloud.setImage(new Image(cloudIconUrl, true));
            } catch (Exception e) { e.printStackTrace(); }

            // Cấu hình chấm online
            onlineIndicator.getStyleClass().add("online-indicator");
            StackPane.setAlignment(onlineIndicator, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(onlineIndicator, new Insets(0, 2, 2, 0)); // Căn lề
            
            // Thêm avatar và chấm online vào StackPane
            // Ban đầu chỉ thêm avatar, chấm online sẽ được thêm/bớt sau
            avatarStack.getChildren().add(avatarCircle);
            avatarStack.setPrefSize(50, 50); // Đặt kích thước cố định

            // --- Cấu hình các phần còn lại ---
            nameLabel.getStyleClass().add("contact-cell-name");
            messageLabel.getStyleClass().add("contact-cell-message");
            timeLabel.getStyleClass().add("contact-cell-time");
            unreadLabel.getStyleClass().add("contact-cell-unread");
            
            infoVBox.getStyleClass().add("contact-cell-info");
            infoVBox.getChildren().addAll(nameLabel, messageLabel);
            
            metaVBox.getStyleClass().add("contact-cell-meta");
            metaVBox.getChildren().addAll(timeLabel, unreadLabel);

            // Cấu hình HBox
            hbox.getStyleClass().add("contact-cell");
            HBox.setHgrow(spacer, Priority.ALWAYS);
            
            hbox.getChildren().addAll(avatarStack, infoVBox, spacer, metaVBox);
        }

        @Override
        protected void updateItem(Contact contact, boolean empty) {
            super.updateItem(contact, empty);
            if (empty || contact == null) {
                setText(null);
                setGraphic(null);
            } else {
                nameLabel.setText(contact.getName());
                messageLabel.setText(contact.getLastMessage());
                timeLabel.setText(contact.getTimestamp());

                // --- Xử lý Avatar và Online ---
                avatarStack.getChildren().clear(); // Xóa cũ
                
                if (contact.isCloud()) {
                    avatarStack.getChildren().add(avatarCloud); // Thêm icon cloud
                } else {
                    // Thêm avatar người dùng
                    avatarStack.getChildren().add(avatarCircle);
                    try {
                        avatarCircle.setFill(new ImagePattern(new Image(contact.getAvatarUrl(), true)));
                    } catch (Exception e) {
                        avatarCircle.setFill(Color.LIGHTGRAY);
                    }
                    
                    // Nếu online, thêm chấm xanh
                    if (contact.isOnline()) {
                        avatarStack.getChildren().add(onlineIndicator);
                    }
                }

                // --- Xử lý số tin chưa đọc ---
                if (contact.getUnreadCount() > 0) {
                    unreadLabel.setText(contact.getUnreadCount() > 9 ? "9+" : String.valueOf(contact.getUnreadCount()));
                    unreadLabel.setVisible(true);
                    unreadLabel.setManaged(true);
                } else {
                    unreadLabel.setVisible(false);
                    unreadLabel.setManaged(false);
                }
                
                setGraphic(hbox);
            }
        }
    }
}
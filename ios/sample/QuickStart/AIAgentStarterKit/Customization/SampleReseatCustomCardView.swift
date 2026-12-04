//
//  SampleReseatCustomCardView.swift
//  QuickStart
//
//  Internal test card for the smoke test app's working custom template, `reseat_custom_v1`.
//
//  The dashboard template answers with `{"title": ..., "description": ...}`. The card draws
//  both and offers one button that posts a reply through the SDK, so a smoke run can check
//  both halves of a custom template: rendering the HTTP body, and sending from the card.
//
//  Module import — source: knowledge/curated/ios/architecture.md
//

#if INTERNAL_SAMPLE_CUSTOM_TEMPLATE
import SendbirdAIAgentMessenger
import UIKit

final class SampleReseatCustomCardView: UIView {

    /// Template id registered in the smoke test app's dashboard.
    static let templateId = "reseat_custom_v1"

    private enum Constants {
        static let inset: CGFloat = 14
        static let spacing: CGFloat = 8
        static let cornerRadius: CGFloat = 12
        static let borderWidth: CGFloat = 1
        static let replyText = "reseat custom 카드 확인"
    }

    private struct Content: Decodable {
        let title: String
        let description: String?
    }

    /// Posts a user message. Wired to the template view's `sendUserMessage(_:)`.
    var onSend: ((String) -> Void)?

    private let stackView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .vertical
        stackView.alignment = .fill
        stackView.spacing = Constants.spacing
        stackView.translatesAutoresizingMaskIntoConstraints = false
        return stackView
    }()

    /// Builds the card, or returns `nil` when the body is not the expected JSON so the
    /// caller can fall back to the diagnostic card.
    init?(content: String?) {
        guard let data = content?.data(using: .utf8),
              let decoded = try? JSONDecoder().decode(Content.self, from: data) else { return nil }
        super.init(frame: .zero)
        self.setup(with: decoded)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) is not supported") }

    private func setup(with content: Content) {
        self.backgroundColor = .secondarySystemGroupedBackground
        self.layer.cornerRadius = Constants.cornerRadius
        self.layer.borderWidth = Constants.borderWidth
        self.layer.borderColor = UIColor.separator.cgColor

        let titleLabel = UILabel()
        titleLabel.text = content.title
        titleLabel.font = .preferredFont(forTextStyle: .headline)
        titleLabel.adjustsFontForContentSizeCategory = true
        titleLabel.numberOfLines = 0
        self.stackView.addArrangedSubview(titleLabel)

        if let description = content.description, description.isEmpty == false {
            let descriptionLabel = UILabel()
            descriptionLabel.text = description
            descriptionLabel.font = .preferredFont(forTextStyle: .subheadline)
            descriptionLabel.adjustsFontForContentSizeCategory = true
            descriptionLabel.textColor = .secondaryLabel
            descriptionLabel.numberOfLines = 0
            self.stackView.addArrangedSubview(descriptionLabel)
        }

        let button = UIButton(type: .system)
        button.setTitle(Constants.replyText, for: .normal)
        button.titleLabel?.font = .preferredFont(forTextStyle: .subheadline)
        button.contentHorizontalAlignment = .leading
        button.accessibilityIdentifier = "SampleReseatCustomCardView.sendButton"
        button.addTarget(self, action: #selector(self.onTapSend), for: .touchUpInside)
        self.stackView.addArrangedSubview(button)

        self.addSubview(self.stackView)
        NSLayoutConstraint.activate([
            self.stackView.leadingAnchor.constraint(equalTo: self.leadingAnchor, constant: Constants.inset),
            self.stackView.trailingAnchor.constraint(equalTo: self.trailingAnchor, constant: -Constants.inset),
            self.stackView.topAnchor.constraint(equalTo: self.topAnchor, constant: Constants.inset),
            self.stackView.bottomAnchor.constraint(equalTo: self.bottomAnchor, constant: -Constants.inset)
        ])
    }

    @objc private func onTapSend() {
        self.onSend?(Constants.replyText)
    }
}

#endif // INTERNAL_SAMPLE_CUSTOM_TEMPLATE

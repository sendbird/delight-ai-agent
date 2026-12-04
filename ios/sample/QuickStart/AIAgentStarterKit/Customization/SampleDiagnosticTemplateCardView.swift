//
//  SampleDiagnosticTemplateCardView.swift
//  QuickStart
//
//  Internal test card for custom templates the sample has no card for.
//
//  The smoke test app registers its own custom templates in the dashboard (for example a
//  working one and one whose HTTP body is broken on purpose). Without a card for them the
//  sample shows the same fallback text for both, so a broken payload looks exactly like a
//  good one. This card shows what actually arrived: the template id, the HTTP status, any
//  error, and the body parsed as JSON, or the raw body when it does not parse.
//
//  Module import — source: knowledge/curated/ios/architecture.md
//  Template data fields are declared in AIAgent/Model/CustomMessageTemplateData.swift.
//

#if INTERNAL_SAMPLE_CUSTOM_TEMPLATE
import SendbirdAIAgentMessenger
import UIKit

final class SampleDiagnosticTemplateCardView: UIView {

    private enum Constants {
        static let inset: CGFloat = 12
        static let spacing: CGFloat = 6
        static let cornerRadius: CGFloat = 12
        static let borderWidth: CGFloat = 1
        static let maxFields = 12
        static let maxRawLength = 400
    }

    private let stackView: UIStackView = {
        let stackView = UIStackView()
        stackView.axis = .vertical
        stackView.alignment = .fill
        stackView.spacing = Constants.spacing
        stackView.translatesAutoresizingMaskIntoConstraints = false
        return stackView
    }()

    init(template: CustomMessageTemplateData) {
        super.init(frame: .zero)
        self.setup()
        self.render(template)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) is not supported") }

    private func setup() {
        self.backgroundColor = .secondarySystemGroupedBackground
        self.layer.cornerRadius = Constants.cornerRadius
        self.layer.borderWidth = Constants.borderWidth
        self.layer.borderColor = UIColor.separator.cgColor
        self.addSubview(self.stackView)
        NSLayoutConstraint.activate([
            self.stackView.leadingAnchor.constraint(equalTo: self.leadingAnchor, constant: Constants.inset),
            self.stackView.trailingAnchor.constraint(equalTo: self.trailingAnchor, constant: -Constants.inset),
            self.stackView.topAnchor.constraint(equalTo: self.topAnchor, constant: Constants.inset),
            self.stackView.bottomAnchor.constraint(equalTo: self.bottomAnchor, constant: -Constants.inset)
        ])
    }

    private func render(_ template: CustomMessageTemplateData) {
        self.addLine("custom template", style: .caption1, color: .secondaryLabel)
        self.addLine(template.templateId, style: .headline, color: .label, monospaced: true)

        let status = template.response.status
        let statusColor: UIColor = (200..<300).contains(status) ? .systemGreen : .systemRed
        self.addLine("HTTP \(status)", style: .subheadline, color: statusColor, monospaced: true)

        if let error = template.error, error.isEmpty == false {
            self.addLine("error: \(error)", style: .footnote, color: .systemRed)
        }

        guard let content = template.response.content, content.isEmpty == false else {
            self.addLine("content 없음", style: .footnote, color: .systemOrange)
            return
        }

        guard let data = content.data(using: .utf8),
              let json = try? JSONSerialization.jsonObject(with: data, options: [.fragmentsAllowed]) else {
            self.addLine("JSON 파싱 실패", style: .subheadline, color: .systemRed)
            self.addLine(String(content.prefix(Constants.maxRawLength)), style: .caption1, color: .secondaryLabel, monospaced: true)
            return
        }

        switch json {
        case let object as [String: Any]:
            self.addLine("JSON object, \(object.count) keys", style: .footnote, color: .systemGreen)
            for key in object.keys.sorted().prefix(Constants.maxFields) {
                self.addLine("\(key): \(Self.describe(object[key]))", style: .caption1, color: .label, monospaced: true)
            }
        case let array as [Any]:
            self.addLine("JSON array, \(array.count) items", style: .footnote, color: .systemGreen)
            for (index, item) in array.prefix(Constants.maxFields).enumerated() {
                self.addLine("[\(index)] \(Self.describe(item))", style: .caption1, color: .label, monospaced: true)
            }
        default:
            self.addLine("JSON value: \(Self.describe(json))", style: .footnote, color: .systemGreen)
        }
    }

    private static func describe(_ value: Any?) -> String {
        switch value {
        case nil, is NSNull:
            return "null"
        case let string as String:
            return "\"\(string.prefix(80))\""
        case let object as [String: Any]:
            return "{\(object.count) keys}"
        case let array as [Any]:
            return "[\(array.count) items]"
        case let some?:
            return String(describing: some)
        }
    }

    private func addLine(
        _ text: String,
        style: UIFont.TextStyle,
        color: UIColor,
        monospaced: Bool = false
    ) {
        let label = UILabel()
        label.text = text
        label.textColor = color
        label.numberOfLines = 0
        label.adjustsFontForContentSizeCategory = true
        let base = UIFont.preferredFont(forTextStyle: style)
        label.font = monospaced
            ? UIFontMetrics(forTextStyle: style).scaledFont(for: .monospacedSystemFont(ofSize: base.pointSize, weight: .regular))
            : base
        self.stackView.addArrangedSubview(label)
    }
}

#endif // INTERNAL_SAMPLE_CUSTOM_TEMPLATE

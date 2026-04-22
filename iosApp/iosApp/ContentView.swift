import SwiftUI
import Shared

struct ContentView: View {
    @StateObject private var controller = OidcController()

    var body: some View {
        NavigationView {
            VStack(spacing: 24) {
                Text("OIDC Auth Sample")
                    .font(.title)
                    .bold()

                switch controller.state {
                case .idle:
                    Button("Login with OIDC") {
                        controller.startLogin()
                    }
                    .buttonStyle(.borderedProminent)

                case .loading:
                    ProgressView("Authenticating…")

                case .success(let tokens):
                    VStack(spacing: 12) {
                        Image(systemName: "checkmark.seal.fill")
                            .font(.system(size: 48))
                            .foregroundColor(.green)
                        Text("Logged in")
                            .font(.headline)
                        Text("Token: \(String(tokens.accessToken.prefix(20)))…")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    Button("Logout", role: .destructive) {
                        controller.logout()
                    }
                    .buttonStyle(.bordered)

                case .error(let message):
                    VStack(spacing: 12) {
                        Image(systemName: "xmark.circle.fill")
                            .font(.system(size: 48))
                            .foregroundColor(.red)
                        Text(message)
                            .foregroundColor(.red)
                            .multilineTextAlignment(.center)
                    }
                    Button("Retry") {
                        controller.startLogin()
                    }
                    .buttonStyle(.borderedProminent)
                }
            }
            .padding(32)
            .navigationBarHidden(true)
        }
    }
}

// MARK: - Auth state bridge

enum OidcState {
    case idle
    case loading
    case success(tokens: OidcTokens)
    case error(message: String)
}

@MainActor
class OidcController: ObservableObject {
    @Published var state: OidcState = .idle

    private let viewModel: OidcViewModel
    // Auth0 テナントの値に合わせて書き換えてください
    // issuer  : https://<your-tenant>.auth0.com
    // clientId: Auth0 ダッシュボード → Applications → Client ID
    // audience: Auth0 ダッシュボード → APIs → API Audience（不要なら nil を渡す）
    private let config = OidcConfig(
        issuer: "https://YOUR_AUTH0_DOMAIN.auth0.com",
        clientId: "YOUR_CLIENT_ID",
        redirectUri: "com.sanariris.oidcauthsample://callback",
        scopes: ["openid", "profile", "email"],
        audience: "https://YOUR_AUTH0_DOMAIN.auth0.com/api/v2/"
    )

    init() {
        let storage = TokenStorage()
        let launcher = IosBrowserLauncher()
        viewModel = OidcFactoryKt.createOidcViewModel(
            tokenStorage: storage,
            browserLauncher: launcher
        )

        // Observe the Kotlin StateFlow via polling (no KMP Flow bridge needed for demo)
        observeState()
    }

    func startLogin() {
        viewModel.startLogin(config: config)
        observeState()
    }

    func logout() {
        viewModel.logout()
        state = .idle
    }

    private func observeState() {
        // Simple polling fallback; replace with kotlinx-coroutines-native-mt flow collector
        // in a production app for real-time updates
        Task {
            while true {
                let ks = viewModel.state.value
                await MainActor.run {
                    self.state = ks.toSwift()
                }
                try? await Task.sleep(nanoseconds: 300_000_000) // 300ms poll
                if case .success = self.state { break }
                if case .error = self.state { break }
            }
        }
    }
}

// MARK: - AuthState conversion

extension AuthState {
    func toSwift() -> OidcState {
        if self is AuthState.Idle { return .idle }
        if self is AuthState.Loading { return .loading }
        if let s = self as? AuthState.Success { return .success(tokens: s.tokens) }
        if let e = self as? AuthState.Error { return .error(message: e.message) }
        return .idle
    }
}

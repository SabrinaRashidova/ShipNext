Authentication
GooLine uses Supabase for authentication. Phone OTP is implemented through a demo OTP provider because real SMS delivery requires an external SMS provider. In demo mode, the verification code is 123456.
The OTP functionality is isolated behind OtpRepository, allowing the demo implementation to be replaced with a real Supabase/SMS implementation without changing the presentation layer.

## Wallet

Wallet and saved-card persistence use separate repository interfaces. Card data is cached in a user-scoped Room table; its schema migration is handled by `WalletDatabase`.

Apply `supabase/migrations/202610110001_wallet_atomic_operations.sql` to the Supabase project before using the revised card and withdrawal operations. Withdrawals create a pending request atomically; a payout provider still needs to be connected before funds are actually transferred.

Top-up is intentionally unavailable until a trusted provider checkout endpoint and verified payment callback are configured. The Android client no longer writes wallet credits directly.

<img width="427" height="875" alt="image" src="https://github.com/user-attachments/assets/c1369625-553e-4888-89ec-72d1d9f8e660" />
<img width="429" height="887" alt="image" src="https://github.com/user-attachments/assets/63d64dc2-7c59-44a6-9813-45e09dea32c1" />


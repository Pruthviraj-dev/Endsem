#include <iostream>
#include <vector>
using namespace std;

int main() {
    int dataBits;

    cout << "Enter number of data bits (4 or 7): ";
    cin >> dataBits;

    if (dataBits != 4 && dataBits != 7) {
        cout << "Only 4 or 7 data bits are allowed.\n";
        return 0;
    }

    int totalBits = (dataBits == 4) ? 7 : 11;
    vector<int> hamming(totalBits + 1);
    cout << "Enter " << dataBits << " data bits: ";

    vector<int> data(dataBits);
    for (int i = 0; i < dataBits; i++) {
        cin >> data[i];
    }
    int j = 0;
    for (int i = 1; i <= totalBits; i++) {
        if (i == 1 || i == 2 || i == 4 || i == 8) {
            continue;
        }
        hamming[i] = data[j];
        j++;
    }
    int r1 = 0;
    for (int i = 1; i <= totalBits; i++) {
        if (i & 1) {
            r1 = r1 ^ hamming[i];
        }
    }
    hamming[1] = r1;

    int r2 = 0;
    for (int i = 1; i <= totalBits; i++) {
        if (i & 2) {
            r2 = r2 ^ hamming[i];
        }
    }
    hamming[2] = r2;

    int r4 = 0;
    for (int i = 1; i <= totalBits; i++) {
        if (i & 4) {
            r4 = r4 ^ hamming[i];
        }
    }
    hamming[4] = r4;

    if (dataBits == 7) {
        int r8 = 0;
        for (int i = 1; i <= totalBits; i++) {
            if (i & 8) {
                r8 = r8 ^ hamming[i];
            }
        }
        hamming[8] = r8;
    }
    cout << "\nGenerated Hamming Code: ";
    for (int i = 1; i <= totalBits; i++) {
        cout << hamming[i] << " ";
    }
    vector<int> received(totalBits + 1);
    cout << "\nEnter the received " << totalBits << " bits: ";
    for (int i = 1; i <= totalBits; i++) {
        cin >> received[i];
    }
    int errorPosition = 0;
    int checkR1 = 0;

    for (int i = 1; i <= totalBits; i++) {
        if (i & 1) {
            checkR1 = checkR1 ^ received[i];
        }
    }

    if (checkR1 == 1)
        errorPosition += 1;

    int checkR2 = 0;

    for (int i = 1; i <= totalBits; i++) {
        if (i & 2) {
            checkR2 = checkR2 ^ received[i];
        }
    }

    if (checkR2 == 1)
        errorPosition += 2;

    int checkR4 = 0;

    for (int i = 1; i <= totalBits; i++) {
        if (i & 4) {
            checkR4 = checkR4 ^ received[i];
        }
    }

    if (checkR4 == 1)
        errorPosition += 4;

    if (dataBits == 7) {
        int checkR8 = 0;
        for (int i = 1; i <= totalBits; i++) {
            if (i & 8) {
                checkR8 = checkR8 ^ received[i];
            }
        }
        if (checkR8 == 1)
            errorPosition += 8;
    }

    if (errorPosition == 0) {
        cout << "No Error Detected!\n";
    }
    else {
        cout << "Error Detected!\n";
        cout << "Error is at position: " << errorPosition << endl;
        received[errorPosition] = received[errorPosition] ^ 1;
        cout << "Corrected Hamming Code: ";
        for (int i = 1; i <= totalBits; i++) {
            cout << received[i] << " ";
        }
        cout << endl;
    }
    return 0;
}
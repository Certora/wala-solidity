// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

// A tuple assigned to targets other than local variables: struct members, array elements,
// and state variables. Each target receives its own component of the right-hand side.
// These writes used to be dropped, so a member read back as exact (found in the
// reflection token $SOCIAL, where a fee split is stored in a memory struct).
contract TupleTargets {
    struct Fees {
        uint256 transferAmount;
        uint256 fee;
    }

    uint256 public kept;
    uint256 public taken;

    // (rounded up, rounded down)
    function split(uint256 t, uint256 pct) internal pure returns (uint256, uint256) {
        uint256 fee = t * pct / 100;
        return (t - fee, fee);
    }

    // --- struct members ---
    function memberUp(uint256 t, uint256 pct) external pure returns (uint256) {
        Fees memory f;
        (f.transferAmount, f.fee) = split(t, pct);
        return f.transferAmount;
    }

    function memberDown(uint256 t, uint256 pct) external pure returns (uint256) {
        Fees memory f;
        (f.transferAmount, f.fee) = split(t, pct);
        return f.fee;
    }

    // a member and a local variable in one assignment
    function mixedMember(uint256 t, uint256 pct) external pure returns (uint256) {
        Fees memory f;
        uint256 fee;
        (f.transferAmount, fee) = split(t, pct);
        return f.transferAmount;
    }

    function mixedLocal(uint256 t, uint256 pct) external pure returns (uint256) {
        Fees memory f;
        uint256 fee;
        (f.transferAmount, fee) = split(t, pct);
        return fee;
    }

    // a skipped component
    function skipped(uint256 t, uint256 pct) external pure returns (uint256) {
        Fees memory f;
        (, f.fee) = split(t, pct);
        return f.fee;
    }

    // the right-hand side is a tuple written in place
    function literal(uint256 t, uint256 pct) external pure returns (uint256) {
        Fees memory f;
        (f.transferAmount, f.fee) = (t, t * pct / 100);
        return f.fee;
    }

    // --- array elements: one direction for the whole array ---
    function elements(uint256 t, uint256 pct) external pure returns (uint256) {
        uint256[] memory a = new uint256[](2);
        (a[0], a[1]) = split(t, pct);
        return a[0];
    }

    // --- controls: the same values through local variables ---
    function localUp(uint256 t, uint256 pct) external pure returns (uint256) {
        (uint256 transferAmount, ) = split(t, pct);
        return transferAmount;
    }

    function localDown(uint256 t, uint256 pct) external pure returns (uint256) {
        (, uint256 fee) = split(t, pct);
        return fee;
    }

    // --- state variables: the assignment must be accepted; a later read is a storage read ---
    function stateTargets(uint256 t, uint256 pct) external returns (uint256) {
        (kept, taken) = split(t, pct);
        return kept;
    }
}
